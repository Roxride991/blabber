package com.example.core.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeSubscriptionResponce {

    private Long Id;

    private Long FollowerId;

    private Set<Long> subscriderIds = new HashSet<>();
}
