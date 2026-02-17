package com.microservices.userprofileservice.repo;

import com.microservices.userprofileservice.entity.UserProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserProfileRepo extends JpaRepository<UserProfile, Long> {
    boolean existsByUsername(String username);

    UserProfile findByUsername(String username);

    Page<UserProfile> findByUsernameStartingWith(String prefix, Pageable pageable);

    List<UserProfile> findByUsernameIn(List<String> usernames);
}
