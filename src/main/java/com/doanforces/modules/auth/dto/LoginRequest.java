package com.doanforces.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;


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
