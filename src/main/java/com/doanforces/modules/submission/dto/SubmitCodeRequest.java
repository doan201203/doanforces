package com.doanforces.modules.submission.dto;

import com.doanforces.common.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

@Data
public class SubmitCodeRequest {

    @NotBlank(message = "Problem ID cannot be blank")
    private String problemId;

    @NotNull(message = "Language is required")
    private Language language;

    @NotBlank(message = "Source code cannot be blank")
    private String sourceCode;

}
