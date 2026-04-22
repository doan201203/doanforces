package com.doanforces.modules.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class RegisterRequest {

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
