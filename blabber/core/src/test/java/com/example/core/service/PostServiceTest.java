package com.example.core.service;

import com.example.core.entity.Post;
import com.example.core.entity.User;
import com.example.core.event.CreatePostApplicationEvent;
import com.example.core.exception.BlabberException;
import com.example.core.repository.PostRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserService userService;

    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private PostService postService;

    @Test
    void findAll_returnsPageFromRepository() {
        var pageable = PageRequest.of(0, 10);
        var posts = List.of(new Post("text", "tag"));
        Page<Post> page = new PageImpl<>(posts, pageable, posts.size());
        when(postRepository.findAll(pageable)).thenReturn(page);

        var result = postService.findAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(postRepository).findAll(pageable);
    }

    @Test
    void create_publishesEventAndSavesPost() {
        Long authorId = 1L;
        var user = new User();
        user.setId(authorId);
        user.setUsername("user");
        when(userService.findById(authorId)).thenReturn(user);

        var postToSave = new Post("text", "tag");
        var savedPost = new Post("text", "tag");
        savedPost.setId(10L);
        savedPost.setAuthor(user);
        when(postRepository.save(any(Post.class))).thenReturn(savedPost);

        var result = postService.create(postToSave, authorId);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getAuthor().getUsername()).isEqualTo("user");
        ArgumentCaptor<CreatePostApplicationEvent> eventCaptor = ArgumentCaptor.forClass(CreatePostApplicationEvent.class);
        verify(publisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getPostId()).isEqualTo(10L);
        assertThat(eventCaptor.getValue().getAuthorId()).isEqualTo(authorId);
    }

    @Test
    void deleteById_throwsWhenPostDoesNotBelongToUser() {
        Long postId = 1L;
        Long userId = 2L;
        when(postRepository.existsByAuthorIdAndId(userId, postId)).thenReturn(false);

        assertThatThrownBy(() -> postService.deleteById(postId, userId))
                .isInstanceOf(BlabberException.class);

        verify(postRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteById_deletesWhenPostExistsForUser() {
        Long postId = 1L;
        Long userId = 2L;
        when(postRepository.existsByAuthorIdAndId(userId, postId)).thenReturn(true);

        postService.deleteById(postId, userId);

        verify(postRepository).deleteById(postId);
    }
}


