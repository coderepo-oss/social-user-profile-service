package com.microservices.userprofileservice.dto.createprofile;

import com.microservices.socialconnect.dto.annotations.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateProfileRequestDto {
    @NotBlank(message = "username is missing..")
    String username;

    @NotBlank(message = "fullName is missing..")
    String fullName;

    @ValidPassword
    String password;

    @NotBlank(message = "email is missing..")
    @Email(message = "please provide valid email..")
    String email;

    String bio;

    String profilePic;
}
