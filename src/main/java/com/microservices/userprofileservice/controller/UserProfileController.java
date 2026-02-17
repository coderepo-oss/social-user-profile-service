package com.microservices.userprofileservice.controller;

import com.microservices.userprofileservice.dto.IsFollowerDto;
import com.microservices.userprofileservice.dto.UpdateProfileRequestDto;
import com.microservices.userprofileservice.dto.UserProfileResponseDto;
import com.microservices.userprofileservice.dto.createprofile.CommonResponseDto;
import com.microservices.userprofileservice.dto.createprofile.CreateProfileRequestDto;
import com.microservices.userprofileservice.entity.UserProfile;
import com.microservices.userprofileservice.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Random;

@RestController
public class UserProfileController {

    private static final List<String> FIRST_NAMES = List.of(
            "aarav", "vivaan", "arohan", "ishaan", "kabir",
            "advait", "reyaan", "vihaan", "ayaan", "rudra",
            "neel", "devansh", "atharv", "lakshya", "shaurya",
            "krishiv", "omkar", "tanmay", "anish", "prithvi",
            "darshan", "chetan", "rohitansh", "manan", "harsha",
            "nishant", "pratham", "ritvik", "parth", "shivansh",
            "arjit", "samar", "vaibhav", "yuvraj", "ranveer",
            "abhinav", "kushal", "madhav", "nikhil", "bhavesh",
            "jayant", "keshav", "lokanath", "mahavir", "niranjan",
            "ojas", "pranay", "raghavendra", "samarth", "tejas",
            "udbhav", "vedant", "yogesh", "zubin", "arvind",
            "bhaskar", "chandru", "devaraj", "eshwar", "girish",
            "hemant", "indrajit", "jayesh", "kiranmay", "lalit",
            "manish", "narayan", "omprakash", "prakash", "quresh",
            "rishabh", "subhash", "tarakesh", "umesh", "vinay",
            "wasim", "xavier", "yatin", "zafar", "anurag"
    );

    private static final List<String> LAST_NAMES = List.of(
            "malviya", "saxena", "shrivastav", "bhonsle", "chitale",
            "gadkari", "ingole", "jadhav", "kanade", "limaye",
            "mokashi", "nandgaonkar", "purohit", "rajwade", "savarkar",
            "thorat", "upadhyay", "vaidya", "waghmare", "zende",
            "agnihotri", "bendre", "choudhari", "dhokale", "ekbote",
            "futane", "gawande", "hingmire", "ingawale", "josan",
            "kaleel", "lagad", "mhatre", "nalawade", "ojha",
            "pansare", "quazi", "rautela", "sonawane", "talele",
            "udgirkar", "vichare", "wankhede", "xeroxwala",
            "yerneni", "zunjare", "ansari", "bukhari", "chaudhry",
            "dar", "farooqui", "gilani", "hashmi", "iqbal",
            "jawed", "khanam", "lakhani", "mirza", "naqvi",
            "osmani", "parvez", "qadri", "rashid", "siddiqui",
            "tanveer", "usmani", "vakil", "wahid", "yaseen",
            "zaidi", "fernandes", "pereira", "gomes", "dsa",
            "lobo", "faria", "rebello", "monteiro", "rodrigues"
    );


    private final UserProfileService userService;
    private final Random random = new Random();

    public UserProfileController(UserProfileService userService) {
        this.userService = userService;
    }

    @GetMapping("/test")
    public String test() {
        return "test";
    }

    // create profile
    @PostMapping("/users")
    public ResponseEntity<?> createProfile(@Valid @RequestBody CreateProfileRequestDto profile) {
        return ResponseEntity.ok(userService.createProfile(profile));
    }

    //get userprofile
    @GetMapping("/users/{username}")
    public ResponseEntity<UserProfileResponseDto> getUserByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }


    //update userprofile
    @PutMapping("/users/{username}")
    public ResponseEntity<CommonResponseDto> updateUser(@PathVariable String username, @RequestBody UpdateProfileRequestDto profile) {
        return ResponseEntity.ok(userService.updateUserProfile(username, profile));
    }

    //follow
    @PostMapping("/users/{targetUsername}/follow")
    public ResponseEntity<CommonResponseDto> followUser(@PathVariable String targetUsername) {
        return ResponseEntity.ok(userService.followUser(targetUsername));
    }

    //unfollow
    @PostMapping("/users/{targetUsername}/unfollow")
    public ResponseEntity<CommonResponseDto> unfollowUser(@PathVariable String targetUsername) {
        return ResponseEntity.ok(userService.unfollowUser(targetUsername));
    }

    //get current user
    @GetMapping("/users/currentUser")
    public String getCurrentUser() {
        return SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
    }

    //followers of a user
    @GetMapping("/users/{targetUsername}/followers")
    public ResponseEntity<List<UserProfileResponseDto>> getFollowersOfTargetUser(@PathVariable String targetUsername) {
        return ResponseEntity.ok(userService.getFollowersOfTargetUser(targetUsername));
    }

    //following list of a user
    @GetMapping("/users/{targetUsername}/following")
    public ResponseEntity<List<UserProfileResponseDto>> getFollowingOfTargetUser(@PathVariable String targetUsername) {
        return ResponseEntity.ok(userService.getFollowingOfTargetUser(targetUsername));
    }

    // is follower
    @GetMapping("/users/{targetUsername}/isfollower")
    public ResponseEntity<IsFollowerDto> isFollower(@PathVariable String targetUsername) {
        return ResponseEntity.ok(userService.isFollower(targetUsername));
    }

    // search user
    @GetMapping("/users/search")
    public ResponseEntity<List<UserProfile>> searchUsers(@RequestParam String q, @RequestParam(defaultValue = "0") String page, @RequestParam(defaultValue = "10") String size) {
        return ResponseEntity.ok(userService.searchUserByUsername(q, page, size));
    }

    // add a profile pic
    @PostMapping("/users/profilepic")
    public ResponseEntity<UserProfile> addProfilePic(@RequestParam("profilePic") MultipartFile profilePic) throws IOException {
        return ResponseEntity.ok().body(userService.addProfilePic(profilePic));
    }

    @PostMapping("/users/chatusers")
    public ResponseEntity<List<UserProfile>> getChatUsers(@RequestBody List<String> chatUsernames){
        return ResponseEntity.ok().body(userService.getChatUserProfiles(chatUsernames));
    }

    //bulk entry of user profiles
    @PostMapping("/bulk")
    public void bulkInsert(@RequestParam int n) {
        CreateProfileRequestDto profile = new CreateProfileRequestDto();
        for (int i = 0; i < n; i++) {
            String[] name = generateUsername();
            profile.setUsername(name[0]);
            profile.setFullName(name[1]);
            profile.setPassword("MPVarma@462");
            profile.setEmail("varmapraneeth300@gmail.com");
            try {
                userService.createProfile(profile);
            } catch (Exception e) {
                System.out.println("unable to store user " + name[0]);
            }
        }
    }


    private String[] generateUsername() {
        String first = FIRST_NAMES.get(random.nextInt(FIRST_NAMES.size()));
        String last = LAST_NAMES.get(random.nextInt(LAST_NAMES.size()));

        String separator = random.nextBoolean() ? "." : "_";
        String suffix = random.nextInt(10) > 7 ? String.valueOf(random.nextInt(100)) : "";
        String[] result = new String[2];
        result[0] = first + separator + last + suffix;
        result[1] = first + " " + last;
        return result;
    }
}
