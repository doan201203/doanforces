package com.doanforces.model.dto.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class UserRegisterRequest {

    // @Blank
    @NotBlank(message = "username can not be empty !")
    @Size(min = 3, max = 30)
    private String username;

    @Email
    @NotBlank(message = "email can not be empty !")
    private String email;

    @NotBlank(message = "password can not be empty !")
    @Size(min = 6)
    private String password;

    @NotBlank(message = "password can not be empty !")
    @Size(min = 6)
    private String confirmPassword;

}
