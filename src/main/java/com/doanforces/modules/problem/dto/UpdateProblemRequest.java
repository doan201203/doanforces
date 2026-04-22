package com.doanforces.modules.problem.dto;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public record UpdateProblemRequest(String title, String content,
                                   String inputDesc, String outputDesc,
                                   Integer timeLimit, Integer memoryLimit,
                                   List<String> tags,
                                   MultipartFile rawTestCaseFile) {
}
