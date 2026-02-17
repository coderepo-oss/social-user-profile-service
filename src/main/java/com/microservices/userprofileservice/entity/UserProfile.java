package com.microservices.userprofileservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
        name = "user_profile",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "username")
        }
)
@Data
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String username;
    String fullName;
    String bio;
    String profilePic;
    int followerCount;
    int followingCount;
}
