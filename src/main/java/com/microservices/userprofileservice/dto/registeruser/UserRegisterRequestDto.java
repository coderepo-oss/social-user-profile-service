package com.microservices.userprofileservice.dto.registeruser;

import com.microservices.socialconnect.dto.annotations.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRegisterRequestDto {

    @NotBlank(message = "missing username..")
    String username;
    @NotBlank(message="missing email..")
    @Email(message = "invalid email..")
    String email;
    @ValidPassword
    String password;
}
