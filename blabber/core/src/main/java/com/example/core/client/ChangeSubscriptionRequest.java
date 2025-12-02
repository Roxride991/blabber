package com.example.core.client;

import com.example.core.entity.SubscriptionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeSubscriptionRequest {

    private Long followeeId;

    private Long FollowerId;

    private SubscriptionType subscriptionType;
}