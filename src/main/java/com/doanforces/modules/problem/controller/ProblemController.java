package com.doanforces.modules.problem.controller;

import com.doanforces.common.response.ApiResponse;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.modules.problem.dto.*;
import com.doanforces.modules.problem.mapper.ProblemMapper;
import com.doanforces.modules.problem.service.ProblemService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/problems")
public class ProblemController {

    private final ProblemService problemService;

    public ProblemController(ProblemService problemService) {
        this.problemService = problemService;
    }

    @GetMapping
    public ApiResponse<Page<ProblemResponse>> getAll(
            @PageableDefault(value = 10, page = 0) Pageable pageable,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) List<String> tags,
            @AuthenticationPrincipal CustomUserDetails user) {
        ProblemFilter filter = ProblemFilter.builder()
                .title(keyword)
                .tags(tags)
                .build();
        Page<ProblemResponse> page = problemService.getAll(pageable, filter, user);
        return ApiResponse.success(page);
    }

    @GetMapping("/{id}")
    public ApiResponse<ProblemResponse> getProblem(@PathVariable String id, @RequestParam(required = false) boolean mine, @AuthenticationPrincipal CustomUserDetails user) {
        return ApiResponse.success(problemService.getProblemById(id, mine, user));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ProblemResponse> createProblem(@RequestBody CreateProblemRequest request) {
        return ApiResponse.success(problemService.createProblem(request));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<String> updateProblem(
            @PathVariable String id,
            @ModelAttribute UpdateProblemRequest request) {
        return ApiResponse.success(problemService.updateProblemById(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteProblem(@PathVariable String id) {
        problemService.deleteProblem(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/jobs/{jobId}/status")
    public ApiResponse<JobStatusDTO> checkJobStatus(@PathVariable String jobId) {

        return ApiResponse.success(problemService.getJobStatus(jobId));
    }
}
