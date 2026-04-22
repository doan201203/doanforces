package com.doanforces.model.dto.user;

import lombok.*;

import javax.validation.constraints.NotBlank;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter @Setter
public class LoginRequest {

    @NotBlank
    private String username;

    @NotBlank
    private String password;
}
