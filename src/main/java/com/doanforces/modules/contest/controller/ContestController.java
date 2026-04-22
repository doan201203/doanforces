package com.doanforces.modules.contest.controller;

import com.doanforces.common.response.ApiResponse;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.modules.contest.dto.*;
import com.doanforces.modules.submission.dto.SubmissionResponse;
import com.doanforces.modules.contest.service.ContestService;
import com.doanforces.modules.submission.dto.SubmitCodeRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contests")
public class ContestController {

    private final ContestService contestService;

    public ContestController(ContestService contestService) {
        this.contestService = contestService;
    }

    @GetMapping
    public ApiResponse<Page<ContestResponse>> getAll(
            @PageableDefault(size = 10)
            Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ApiResponse.success(contestService.getAll(pageable, user));
    }

    @PostMapping
    public ApiResponse<ContestResponse> createContest(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestBody CreateContestRequest request) {
        return ApiResponse.success(contestService.createContest(user, request));
    }

    @GetMapping("/{id}")
    public ApiResponse<ContestDetailResponse> getContest(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable String id) {
        return ApiResponse.success(contestService.getContest(id, user));
    }

    @PostMapping("/{id}/problems")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ContestProblemResponse> addProblemToContest(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable String id,
            @RequestBody ContestProblemRequest request) {
        return ApiResponse.success(contestService.addProblemToContest(user, id, request));
    }

    @PostMapping("/{id}/register")
    public ApiResponse<ContestRegistrationResponse> registerContest(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable String id) {
        return ApiResponse.success(contestService.registerContest(user, id));
    }

    @PostMapping("/{id}/problem/{displayId}")
    public ApiResponse<SubmissionResponse> submit(@AuthenticationPrincipal CustomUserDetails user,
            @PathVariable(name = "id") String contestId,
            @PathVariable String displayId,
            @RequestBody SubmitCodeRequest request) {
        return ApiResponse.success(contestService.submitCode(user, contestId, displayId, request));
    }

    @GetMapping("/{id}/standing")
    public ApiResponse<Page<ContestStandingResponse>> getContestStanding(@PathVariable String id,
            @PageableDefault(size = 50) Pageable pageable) {
        return ApiResponse.success(contestService.getContestStanding(id, pageable));
    }

    @GetMapping("/{id}/standing/me")
    public ApiResponse<List<ContestStandingDetailResponse>> mySubmission(@PathVariable String id,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ApiResponse.success(contestService.getMySubmission(id, user));
    }

    @GetMapping("/me/registrations")
    public ApiResponse<List<ContestMyRegistrationResponse>> getMyRegistrations(
            @AuthenticationPrincipal CustomUserDetails user) {
        return ApiResponse.success(contestService.getMyRegistrations(user));
    }

    @GetMapping("/{id}/problems/{displayId}/status")
    public ApiResponse<ContestStandingDetailResponse> getMyProblemStatus(
            @PathVariable String id,
            @PathVariable String displayId,
            @AuthenticationPrincipal CustomUserDetails user) {
        return ApiResponse.success(contestService.getMyProblemStatus(id, displayId, user));
    }
}
