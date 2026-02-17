package com.microservices.userprofileservice.dto;

import lombok.Data;

@Data
public class UserProfileResponseDto {
    String username;
    String bio;
    String fullName;
    String profilePic;
    int followerCount;
    int followingCount;
}
