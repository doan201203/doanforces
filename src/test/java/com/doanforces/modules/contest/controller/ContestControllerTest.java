package com.doanforces.modules.contest.controller;

import com.doanforces.common.enums.Language;
import com.doanforces.common.enums.SubmissionStatus;
import com.doanforces.common.response.ApiResponse;
import com.doanforces.modules.contest.dto.ContestMyRegistrationResponse;
import com.doanforces.modules.contest.dto.ContestStandingDetailResponse;
import com.doanforces.modules.contest.service.ContestService;
import com.doanforces.modules.submission.dto.SubmissionResponse;
import com.doanforces.modules.submission.dto.SubmitCodeRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ContestControllerTest {

    @Mock
    private ContestService contestService;

    @InjectMocks
    private ContestController contestController;

    @Test
    void submit_ReturnsSuccessResponseWithSubmissionData() {
        String username = "user@example.com";
        String contestId = "contest-1";
        String displayId = "A";

        SubmitCodeRequest request = new SubmitCodeRequest();
        request.setProblemId("problem-1");
        request.setLanguage(Language.CPP);
        request.setSourceCode("public class Main { public static void main(String[] args) {} }");

        SubmissionResponse submissionResponse = SubmissionResponse.builder()
                .id("submission-1")
                .userId("user-1")
                .problemId("problem-1")
                .language(Language.CPP)
                .status(SubmissionStatus.PENDING)
                .build();

        when(contestService.submitCode(username, contestId, displayId, request)).thenReturn(submissionResponse);

        ApiResponse<SubmissionResponse> response = contestController.submit(username, contestId, displayId, request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        assertEquals("Success", response.getMessage());
        assertNotNull(response.getData());
        assertEquals("submission-1", response.getData().getId());
        verify(contestService).submitCode(username, contestId, displayId, request);
    }

    @Test
    void getMyRegistrations_ReturnsSuccessResponseWithData() {
        String username = "user@example.com";

        List<ContestMyRegistrationResponse> registrations = List.of(
                new ContestMyRegistrationResponse(
                        "contest-1",
                        "Weekly Contest",
                        Instant.parse("2026-03-28T10:00:00Z"),
                        Instant.parse("2026-03-28T12:00:00Z"),
                        false,
                        true
                )
        );

        when(contestService.getMyRegistrations(username)).thenReturn(registrations);

        ApiResponse<List<ContestMyRegistrationResponse>> response = contestController.getMyRegistrations(username);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        assertEquals("Success", response.getMessage());
        assertNotNull(response.getData());
        assertEquals(1, response.getData().size());
        assertEquals("contest-1", response.getData().get(0).contestId());
        verify(contestService).getMyRegistrations(username);
    }

    @Test
    void getMyProblemStatus_ReturnsSuccessResponseWithData() {
        String username = "user@example.com";
        String contestId = "contest-1";
        String displayId = "A";

        ContestStandingDetailResponse detail = new ContestStandingDetailResponse(
                "standing-1",
                "A",
                100.0,
                true,
                2
        );

        when(contestService.getMyProblemStatus(contestId, displayId, username)).thenReturn(detail);

        ApiResponse<ContestStandingDetailResponse> response = contestController.getMyProblemStatus(
                contestId,
                displayId,
                username
        );

        assertNotNull(response);
        assertEquals(200, response.getCode());
        assertEquals("Success", response.getMessage());
        assertNotNull(response.getData());
        assertEquals("A", response.getData().displayId());
        verify(contestService).getMyProblemStatus(contestId, displayId, username);
    }
}
