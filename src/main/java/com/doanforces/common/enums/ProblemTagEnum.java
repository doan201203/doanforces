package com.doanforces.common.enums;

import lombok.*;

import java.util.Arrays;
import java.util.Optional;

@AllArgsConstructor
@Getter
public enum ProblemTagEnum {

    DP("Dynamic Programming"),
    BINARY_SEARCH("Binary Search"),
    IMPLEMENTATION("Implementation"),
    CONSTRUCTIVE("Constructive");

    private final String tag;

    public static boolean isValid(String value) {
        return fromValue(value).isPresent();
    }

    public static Optional<ProblemTagEnum> fromValue(String value) {
        if (value == null) {
            return Optional.empty();
        }

        return Arrays.stream(values())
                .filter(e -> e.name().equalsIgnoreCase(value) || e.getTag().equalsIgnoreCase(value))
                .findFirst();
    }
}
