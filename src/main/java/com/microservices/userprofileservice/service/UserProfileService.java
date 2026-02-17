package com.microservices.userprofileservice.service;

import com.microservices.userprofileservice.dto.IsFollowerDto;
import com.microservices.userprofileservice.dto.UpdateProfileRequestDto;
import com.microservices.userprofileservice.dto.UserProfileResponseDto;
import com.microservices.userprofileservice.dto.createprofile.CommonResponseDto;
import com.microservices.userprofileservice.dto.createprofile.CreateProfileRequestDto;
import com.microservices.userprofileservice.dto.registeruser.UserRegisterRequestDto;
import com.microservices.userprofileservice.dto.registeruser.UserRegisterResponseDto;
import com.microservices.userprofileservice.entity.Followers;
import com.microservices.userprofileservice.entity.UserProfile;
import com.microservices.userprofileservice.exception.ExternalServiceException;
import com.microservices.userprofileservice.exception.SocialConnectException;
import com.microservices.userprofileservice.repo.FollowerRepo;
import com.microservices.userprofileservice.repo.UserProfileRepo;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserProfileService {
    private final UserProfileRepo userRepo;
    private final FollowerRepo followerRepo;
    private final WebClient webClient;
    private final UserEventProducer eventProducer;
    @Value("${folderpath}")
    private String folderPath;

    public UserProfileService(UserProfileRepo userRepo, WebClient webClient, FollowerRepo followerRepo, UserEventProducer eventProducer) {
        this.userRepo = userRepo;
        this.webClient = webClient;
        this.followerRepo = followerRepo;
        this.eventProducer = eventProducer;
    }


    public CommonResponseDto createProfile(CreateProfileRequestDto profileDto) {

        UserRegisterRequestDto registerUserDto = new UserRegisterRequestDto();

        registerUserDto.setUsername(profileDto.getUsername());
        registerUserDto.setEmail(profileDto.getEmail());
        registerUserDto.setPassword(profileDto.getPassword());

        try {
            UserRegisterResponseDto response = webClient.post()
                    .uri("http://localhost:8081/auth/register")
                    .header("Content-Type", "application/json")
                    .bodyValue(registerUserDto)
                    .retrieve()
                    .bodyToMono(UserRegisterResponseDto.class)
                    .block();
        } catch (HttpClientErrorException exception) {
            throw new ExternalServiceException("AUTH_SERVICE :: HttpClientErrorException :: REGISTER_API :: " + exception.getMessage(), exception.getStatusCode());
        } catch (HttpServerErrorException exception) {
            throw new ExternalServiceException("AUTH_SERVICE :: HttpsServerErrorException :: REGISTER_API :: " + exception.getMessage(), exception.getStatusCode());
        } catch (Exception exception) {
            throw new ExternalServiceException("AUTH_SERVICE :: EXCEPTION :: REGISTER_API :: " + exception.getMessage());
        }


        UserProfile profile = new UserProfile();

        profile.setUsername(profileDto.getUsername());
        profile.setBio(profileDto.getBio());
        profile.setFullName(profileDto.getFullName());
        profile.setProfilePic(profileDto.getProfilePic());

        CommonResponseDto profileResponseDto = new CommonResponseDto();
        profileResponseDto.setUsername(profileDto.getUsername());
        profileResponseDto.setAcknowledgment("user profile created successfully");
        userRepo.save(profile);

        return profileResponseDto;
    }


    public UserProfileResponseDto getUserByUsername(String username) {
        UserProfile userProfile = userRepo.findByUsername(username);
        if (userProfile == null)
            throw new SocialConnectException("profile not found ..");
        UserProfileResponseDto response = new UserProfileResponseDto();
        //mapping
        response.setUsername(username);
        response.setProfilePic(userProfile.getProfilePic());
        response.setFullName(userProfile.getFullName());
        response.setBio(userProfile.getBio());
        response.setFollowerCount(userProfile.getFollowerCount());
        response.setFollowingCount(userProfile.getFollowingCount());

        return response;
    }

    public CommonResponseDto updateUserProfile(String username, UpdateProfileRequestDto profileDto) {
        UserProfile userProfile = userRepo.findByUsername(username);
        if (userProfile == null) {
            throw new SocialConnectException("profile not found ..");
        }

        if (profileDto.getProfilePic() != null) {
            userProfile.setProfilePic(profileDto.getProfilePic());
        }
        if (profileDto.getBio() != null) {
            userProfile.setBio(profileDto.getBio());
        }
        if (profileDto.getFullName() != null) {
            userProfile.setFullName(profileDto.getFullName());
        }

        userRepo.save(userProfile);

        CommonResponseDto response = new CommonResponseDto();
        response.setAcknowledgment("userprofile is updated successfully");
        response.setUsername(username);
        return response;
    }

    public CommonResponseDto followUser(String targetUsername) {
        String currentUsername;
        currentUsername = SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
        if (!userRepo.existsByUsername(targetUsername)) {
            throw new SocialConnectException("target userprofile not found ..");
        }

        if (followerRepo.existsByFollowerAndFollowee(currentUsername, targetUsername)) {
            throw new SocialConnectException("current user is already a follower of " + targetUsername);
        }

        UserProfile targetUserProfile = userRepo.findByUsername(targetUsername);
        UserProfile currentUserProfile = userRepo.findByUsername(currentUsername);

        Followers followersObject = new Followers();
        followersObject.setFollower(currentUsername);
        followersObject.setFollowee(targetUsername);
        followerRepo.save(followersObject);
        targetUserProfile.setFollowerCount(followerRepo.countByFollowee(targetUsername));
        currentUserProfile.setFollowingCount(followerRepo.countByFollower(currentUsername));
        userRepo.save(targetUserProfile);
        userRepo.save(currentUserProfile);
//        eventProducer.publishUserFollowedEvent(followersObject);
        CommonResponseDto response = new CommonResponseDto();
        response.setAcknowledgment("you have started following " + targetUsername + " !!");
        return response;
    }

    public CommonResponseDto unfollowUser(String targetUsername) {
        String currentUsername;
        currentUsername = SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
        if (!userRepo.existsByUsername(targetUsername)) {
            throw new SocialConnectException("target userprofile not found ..");
        }
        if (!followerRepo.existsByFollowerAndFollowee(currentUsername, targetUsername)) {
            throw new SocialConnectException("current user is not a follower of target user, so unfollow cannot be processed ..");
        }

        UserProfile targetUserProfile = userRepo.findByUsername(targetUsername);
        UserProfile currentUserProfile = userRepo.findByUsername(currentUsername);

        Followers followersObject = followerRepo.findByFollowerAndFollowee(currentUsername, targetUsername);
//        eventProducer.publishUserUnfollowedUserEvent(followersObject);
        followerRepo.delete(followersObject);

        targetUserProfile.setFollowerCount(followerRepo.countByFollowee(targetUsername));
        currentUserProfile.setFollowingCount(followerRepo.countByFollower(currentUsername));
        userRepo.save(targetUserProfile);
        userRepo.save(currentUserProfile);

        CommonResponseDto response = new CommonResponseDto();
        response.setAcknowledgment("u have unfollowed " + targetUsername + ".");
        return response;
    }

    public List<UserProfileResponseDto> getFollowersOfTargetUser(String targetUsername) {
        List<UserProfileResponseDto> response = new ArrayList<>();
        List<Followers> followersList = followerRepo.findByFollowee(targetUsername);
        for (Followers follower : followersList) {
            UserProfile userProfile = userRepo.findByUsername(follower.getFollower());
            UserProfileResponseDto userProfileDto = new UserProfileResponseDto();
            userProfileDto.setProfilePic(userProfile.getProfilePic());
            userProfileDto.setFollowingCount(userProfile.getFollowingCount());
            userProfileDto.setFollowerCount(userProfile.getFollowerCount());
            userProfileDto.setBio(userProfile.getBio());
            userProfileDto.setUsername(userProfile.getUsername());
            userProfileDto.setFullName(userProfile.getFullName());
            response.add(userProfileDto);
        }
        return response;
    }

    public List<UserProfileResponseDto> getFollowingOfTargetUser(String targetUsername) {
        List<UserProfileResponseDto> response = new ArrayList<>();
        List<Followers> followingList = followerRepo.findByFollower(targetUsername);
        for (Followers follower : followingList) {
            UserProfile userProfile = userRepo.findByUsername(follower.getFollowee());
            UserProfileResponseDto userProfileDto = new UserProfileResponseDto();
            userProfileDto.setProfilePic(userProfile.getProfilePic());
            userProfileDto.setFollowingCount(userProfile.getFollowingCount());
            userProfileDto.setFollowerCount(userProfile.getFollowerCount());
            userProfileDto.setBio(userProfile.getBio());
            userProfileDto.setUsername(userProfile.getUsername());
            userProfileDto.setFullName(userProfile.getFullName());
            response.add(userProfileDto);
        }
        return response;
    }

    public @Nullable UserProfile getCurrentUserProfile() {
        return userRepo.findByUsername(SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
    }

    public List<UserProfile> searchUserByUsername(String q, String page, String size) {
        String prefix = q.toLowerCase().trim();
        Pageable pageable = PageRequest.of(Integer.parseInt(page), Integer.parseInt(size));
        return userRepo.findByUsernameStartingWith(prefix, pageable).getContent();
    }

    public @Nullable IsFollowerDto isFollower(String targetUsername) {
        IsFollowerDto isFollowerDto = new IsFollowerDto();
        isFollowerDto.setFollower(followerRepo.existsByFollowerAndFollowee(SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString(), targetUsername));
        return isFollowerDto;
    }

    public UserProfile addProfilePic(MultipartFile profilePic) throws IOException {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        String fileName = profilePic.getOriginalFilename();
        Path path = Paths.get(folderPath, fileName);
        File file = new File(folderPath);
        if (!file.exists()) {
            file.mkdirs();
        }
        Files.copy(profilePic.getInputStream(), path);
        String mediaPath = "/media/profiles/" + fileName;
        UserProfile userProfile = userRepo.findByUsername(username);
        userProfile.setProfilePic(mediaPath);
        userRepo.save(userProfile);
        return userProfile;
    }

    public List<UserProfile> getChatUserProfiles(List<String> chatUsernames) {
        return userRepo.findByUsernameIn(chatUsernames);
    }
}
