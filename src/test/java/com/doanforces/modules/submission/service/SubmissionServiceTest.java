//package com.doanforces.modules.submission.service;
//
//import com.doanforces.common.enums.ErrorCode;
//import com.doanforces.common.exception.BusinessException;
//import com.doanforces.common.util.CustomUserDetails;
//import com.doanforces.config.RabbitMqConfig;
//import com.doanforces.modules.problem.entity.Problem;
//import com.doanforces.modules.problem.service.ProblemService;
//import com.doanforces.modules.submission.dto.JudgeTask;
//import com.doanforces.modules.submission.dto.SubmitCodeRequest;
//import com.doanforces.modules.submission.entity.Submission;
//import com.doanforces.modules.submission.mapper.SubmissionMapper;
//import com.doanforces.modules.submission.repository.SubmissionRepository;
//import com.doanforces.modules.user.entity.User;
//import com.doanforces.modules.user.repository.UserRepository;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class SubmissionServiceTest {
//
//    @Mock
//    private UserRepository userRepository;
//
//    @Mock
//    private ProblemService problemService;
//
//    @Mock
//    private SubmissionMapper submissionMapper;
//
//    @Mock
//    private RabbitTemplate rabbitTemplate;
//
//    @Mock
//    private SubmissionRepository submissionRepository;
//
//    @InjectMocks
//    private SubmissionService submissionService;
//
//    private CustomUserDetails userDetails;
//    private SubmitCodeRequest request;
//    private User user;
//    private Problem problem;
//    private Submission submission;
//
//    @BeforeEach
//    void setUp() {
//        userDetails = new CustomUserDetails("sakura14743@gmail.com", null);
//
//        // Normally SubmitCodeRequest would be created using new or builder, using a
//        // simple object here if possible.
//        // We will mock the mapper so it doesn't matter much.
//        request = new SubmitCodeRequest();
//        // Since SubmitCodeRequest might not have setters directly accessible if it's a
//        // record or has specific builder,
//        // we'll rely on Mockito if needed. Assuming standard getters for problemId.
//
//        user = new User();
//        user.setId("user-id");
//        user.setEmail("test@example.com");
//
//        problem = new Problem();
//        problem.setId("problem-id");
//        problem.setTimeLimit(2000L);
//        problem.setMemoryLimit(256L);
//
//        submission = new Submission();
//        submission.setId("submission-id");
//        submission.setLanguage("JAVA");
//        submission.setSourceCode("public class Main {}");
//    }
//
//    @Test
//    void submitCode_Success() {
//        // Arrange
//        when(userRepository.findByEmail(userDetails.getEmail())).thenReturn(Optional.of(user));
//        when(problemService.getProblemById(any())).thenReturn(problem);
//        when(submissionMapper.toSubmission(request)).thenReturn(submission);
//        when(submissionRepository.save(submission)).thenReturn(submission);
//
//        // Act
//        Submission result = submissionService.submitCode(userDetails, request);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals("submission-id", result.getId());
//
//        verify(userRepository).findByEmail("test@example.com");
//        verify(problemService).getProblemById(request.getProblemId());
//        verify(submissionMapper).toSubmission(request);
//        verify(submissionRepository).save(submission);
//
//        // Verify RabbitMQ message sent
//        ArgumentCaptor<JudgeTask> taskCaptor = ArgumentCaptor.forClass(JudgeTask.class);
//        verify(rabbitTemplate).convertAndSend(
//                eq(RabbitMqConfig.JUDGE_EXCHANGE),
//                eq(RabbitMqConfig.JUDGE_ROUTING_KEY),
//                taskCaptor.capture());
//
//        JudgeTask sentTask = taskCaptor.getValue();
//        assertNotNull(sentTask);
//        assertEquals("submission-id", sentTask.getSubmissionId());
//        assertEquals("problem-id", sentTask.getProblemId());
//        assertEquals("JAVA", sentTask.getLanguage());
//        assertEquals("public class Main {}", sentTask.getSourceCode());
//        assertEquals(2000L, sentTask.getTimeLimit());
//        assertEquals(256L, sentTask.getMemoryLimit());
//    }
//
//    @Test
//    void submitCode_UserNotFound() {
//        // Arrange
//        when(userRepository.findByEmail(userDetails.getEmail())).thenReturn(Optional.empty());
//
//        // Act & Assert
//        BusinessException exception = assertThrows(BusinessException.class, () ->
//                submissionService.submitCode(userDetails, request));
//
//        assertEquals(ErrorCode.USER_NOT_FOUND, exception.getErrorCode());
//
//        verify(userRepository).findByEmail("test@example.com");
//        verify(problemService, never()).getProblemById(any());
//        verify(submissionMapper, never()).toSubmission(any());
//        verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), any(Object.class));
//        verify(submissionRepository, never()).save(any());
//    }
//}
