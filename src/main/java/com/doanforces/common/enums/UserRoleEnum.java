package com.doanforces.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public enum UserRoleEnum {

    USER("nguoi dung"),
    ADMIN("quan tri vien"),
    BAN("nguoi dung bi vi pham");

    private String text;
}
