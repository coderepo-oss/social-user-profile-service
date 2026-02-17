package com.microservices.userprofileservice.dto;

import lombok.Data;

@Data
public class UpdateProfileRequestDto {
    String username;
    String fullName;
    String bio;
    String profilePic;
}
