package com.doanforces.modules.problem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreateProblemRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Content is required")
    private String content;

    private String inputDesc;
    private String outputDesc;

    @NotNull(message = "Time limit is required")
    private Long timeLimit;

    @NotNull(message = "Memory limit is required")
    private Long memoryLimit;

    private List<String> tags;
}
