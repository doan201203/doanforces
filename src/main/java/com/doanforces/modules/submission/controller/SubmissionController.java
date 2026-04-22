package com.doanforces.modules.submission.controller;

import com.doanforces.common.response.ApiResponse;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.modules.submission.dto.SubmissionResponse;
import com.doanforces.modules.submission.dto.SubmitCodeRequest;
import com.doanforces.modules.submission.mapper.SubmissionMapper;
import com.doanforces.modules.submission.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final SubmissionMapper submissionMapper;

    public SubmissionController(SubmissionService submissionService, SubmissionMapper submissionMapper) {
        this.submissionService = submissionService;
        this.submissionMapper = submissionMapper;
    }

    @PostMapping
    public ApiResponse<SubmissionResponse> submitCode(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody SubmitCodeRequest request) {
        return ApiResponse.success(submissionMapper.toResponse(submissionService.submitCode(user, request)));
    }

    @GetMapping("/{id}")
    public ApiResponse<SubmissionResponse> getSubmission(@PathVariable String id) {
        return ApiResponse.success(submissionMapper.toResponse(submissionService.getSubmission(id)));
    }

    @GetMapping
    public ApiResponse<Page<SubmissionResponse>> getSubmissions(
            @RequestParam(required = false) String problemId,
            @RequestParam(required = false) boolean me,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String language,
            @AuthenticationPrincipal CustomUserDetails user,
            @PageableDefault(value = 10, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.success(submissionService.getSubmissions(problemId, me, language, status ,user, pageable));
    }
}
