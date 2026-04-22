package com.doanforces.common.util;

import com.doanforces.modules.user.entity.User;
import lombok.*;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomUserDetails implements UserDetails {

    private String id;
    private Boolean activated;
    private Collection<? extends GrantedAuthority> roles;

    public static CustomUserDetails fromUser(User user) {
        return new CustomUserDetails(
                user.getId(),
                user.getActivated(),

                user.getRoles().stream()
                        .map(x -> new SimpleGrantedAuthority(x.getRole().name()))
                        .collect(Collectors.toList()));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.roles;
    }

    @Override
    public @Nullable String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return this.id;
    }

    @Override
    public boolean isEnabled() {
        return this.activated;
    }

    public boolean hasRole(String string) {
        return this.roles.stream().anyMatch(role -> role.getAuthority().equals(string));
    }
}
