package com.microservices.userprofileservice.repo;

import com.microservices.userprofileservice.entity.Followers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;



@Repository
public interface FollowerRepo extends JpaRepository<Followers, Long> {
    boolean existsByFollowerAndFollowee(String follower, String followee);
    Followers findByFollowerAndFollowee(String follower, String followee);
    List<Followers> findByFollowee(String followee);
    List<Followers> findByFollower(String follower);
    int countByFollowee(String followee);
    int countByFollower(String follower);
}
