package com.example.core.service;

import com.example.core.entity.Subscription;
import com.example.core.entity.SubscriptionType;
import com.example.core.entity.User;
import com.example.core.event.SubscriptionChangeApplicationEvent;
import com.example.core.exception.BlabberException;
import com.example.core.repository.SubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private SubscriptionService subscriptionService;

    @Test
    void subscribe_throwsOnNullIds() {
        assertThatThrownBy(() -> subscriptionService.subscribe(null, 1L))
                .isInstanceOf(BlabberException.class);
        assertThatThrownBy(() -> subscriptionService.subscribe(1L, null))
                .isInstanceOf(BlabberException.class);
    }

    @Test
    void subscribe_savesAndPublishesEventWhenNotExists() {
        Long followerId = 1L;
        Long followeeId = 2L;
        var follower = new User();
        follower.setId(followerId);
        var followee = new User();
        followee.setId(followeeId);

        when(userService.findById(followerId)).thenReturn(follower);
        when(userService.findById(followeeId)).thenReturn(followee);
        when(subscriptionRepository.existsByFollowerIdAndFolloweeId(followerId, followeeId)).thenReturn(false);

        subscriptionService.subscribe(followerId, followeeId);

        verify(subscriptionRepository).save(any(Subscription.class));
        ArgumentCaptor<SubscriptionChangeApplicationEvent> eventCaptor = ArgumentCaptor.forClass(SubscriptionChangeApplicationEvent.class);
        verify(publisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getType()).isEqualTo(SubscriptionType.SUBSCRIBE);
    }

    @Test
    void unsubscribe_throwsOnNullIds() {
        assertThatThrownBy(() -> subscriptionService.unsubscribe(null, 1L))
                .isInstanceOf(BlabberException.class);
        assertThatThrownBy(() -> subscriptionService.unsubscribe(1L, null))
                .isInstanceOf(BlabberException.class);
    }

    @Test
    void unsubscribe_deletesAndPublishesEventWhenExists() {
        Long followerId = 1L;
        Long followeeId = 2L;
        when(subscriptionRepository.existsByFollowerIdAndFolloweeId(followerId, followeeId)).thenReturn(true);

        subscriptionService.unsubscribe(followerId, followeeId);

        verify(subscriptionRepository).deleteByFollowerIdAndFolloweeId(followerId, followeeId);
        ArgumentCaptor<SubscriptionChangeApplicationEvent> eventCaptor = ArgumentCaptor.forClass(SubscriptionChangeApplicationEvent.class);
        verify(publisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getType()).isEqualTo(SubscriptionType.UNSUBSCRIBE);
    }

    @Test
    void getFollowers_returnsRepositoryResult() {
        Long followeeId = 2L;
        var users = List.of(new User());
        when(subscriptionRepository.findFollowersByFolloweeId(followeeId)).thenReturn(users);

        var result = subscriptionService.getFollowers(followeeId);

        assertThat(result).hasSize(1);
        verify(subscriptionRepository).findFollowersByFolloweeId(followeeId);
    }
}


