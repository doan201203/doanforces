package com.doanforces.modules.judge.worker;

import com.doanforces.common.enums.EventType;
import com.doanforces.common.enums.ProblemErrorCode;
import com.doanforces.common.enums.SubmissionStatus;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.websocket.Event;
import com.doanforces.common.websocket.EventPublisher;
import com.doanforces.config.RabbitMqConfig;
import com.doanforces.modules.contest.dto.SubmissionJudgedEvent;
import com.doanforces.modules.contest.entity.ContestMode;
import com.doanforces.modules.judge.client.GoJudgeClient;
import com.doanforces.modules.judge.dto.GoJudgeRequest;
import com.doanforces.modules.judge.dto.GoJudgeResponse;
import com.doanforces.modules.judge.strategy.LanguageStrategyFactory;
import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.problem.entity.TestCase;
import com.doanforces.modules.problem.repository.ProblemRepository;
import com.doanforces.modules.problem.repository.TestCaseRepository;
import com.doanforces.modules.submission.dto.JudgeEventType;
import com.doanforces.modules.submission.dto.JudgeTask;
import com.doanforces.modules.submission.dto.SubmissionResponse;
import com.doanforces.modules.submission.entity.Submission;
import com.doanforces.modules.submission.mapper.SubmissionMapper;
import com.doanforces.modules.submission.repository.SubmissionRepository;
import com.doanforces.modules.submission.service.SubmissionService;
import com.doanforces.modules.submission.websocket.SubmissionPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Component
@Slf4j(topic = "JUDGE-WORKER")
public class JudgeWorker {

    private final SubmissionService submissionService;
    private final GoJudgeClient goJudgeClient;
    private final LanguageStrategyFactory languageStrategyFactory;
    private final SubmissionRepository submissionRepository;
    private final TestCaseRepository testCaseRepository;
    private final ProblemRepository problemRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final SubmissionPublisher submissionPublisher;
    private final EventPublisher<SubmissionResponse> eventPublisher;
    private final SubmissionMapper submissionMapper;

    public JudgeWorker(SubmissionService submissionService, GoJudgeClient goJudgeClient,
                       LanguageStrategyFactory languageStrategyFactory, SubmissionRepository submissionRepository,
                       TestCaseRepository testCaseRepository, ProblemRepository problemRepository, ApplicationEventPublisher applicationEventPublisher, SubmissionPublisher submissionPublisher, EventPublisher<SubmissionResponse> eventPublisher, SubmissionMapper submissionMapper) {
        this.submissionService = submissionService;
        this.goJudgeClient = goJudgeClient;
        this.languageStrategyFactory = languageStrategyFactory;
        this.submissionRepository = submissionRepository;
        this.testCaseRepository = testCaseRepository;
        this.problemRepository = problemRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.submissionPublisher = submissionPublisher;
        this.eventPublisher = eventPublisher;
        this.submissionMapper = submissionMapper;
    }

    @RabbitListener(queues = RabbitMqConfig.JUDGE_QUEUE)
    public void processJudgeTask(JudgeTask task) {
        log.info("Received judge task for submission: {}", task.getSubmissionId());

        var prob = getProblemById(task.getProblemId());
        var submission = submissionService.getSubmission(task.getSubmissionId());
        String sourceCode = submission.getSourceCode();
        var strategy = languageStrategyFactory.getStrategy(submission.getLanguage());

        submission.setStatus(SubmissionStatus.JUDGING);
        var savedSubmission = submissionRepository.save(submission);

//        eventPublisher.publish(new Event<SubmissionResponse>(
//                EventType.SUBMISSION_CREATED,
//                submissionMapper.toResponse(savedSubmission)
//        ));

        publishEvent(task.getUserId(), submission, JudgeEventType.STATUS_CHANGED, 0);

        try {
            var compileCmd = strategy.buildCompileCmd(sourceCode);
            String fileId = null;

            if (compileCmd != null) {
                var response = goJudgeClient.run(GoJudgeRequest.builder().cmd(List.of(compileCmd)).build()).get(0);
                if (!"Accepted".equals(response.getStatus())) {
                    String errorMessage = extractCompileError(response);
                    finalizeSubmission(task, submission, SubmissionStatus.COMPILATION_ERROR, errorMessage, 0.0);
                    return;
                }

                if (response.getFileIds() != null && !response.getFileIds().isEmpty()) {
                    fileId = response.getFileIds().values().iterator().next();
                } else {
                    finalizeSubmission(task, submission, SubmissionStatus.SYSTEM_ERROR,
                            "Compiler output missing", 0.0);
                    return;
                }
            }

            // Execution Loop
            var testcases = testCaseRepository.findByProblemIdOrderByOrderIndex(prob.getId());
            if (testcases.isEmpty()) {
                finalizeSubmission(task, submission, SubmissionStatus.SYSTEM_ERROR,
                        "No testcases configured for this problem", 0.0);
                return;
            }
            Long maxTimeNs = 0L;
            Long maxMemoryBytes = 0L;
//            Long passedCount = 0L;
            Double score = 0.;
            boolean allPassed = true;

            for (TestCase tc : testcases) {
                String inputPath = prob.getTestCasePath() + "/" + tc.getInputFile();
                String outputPath = prob.getTestCasePath() + "/" + tc.getOutputFile();
                String inputContent = Files.readString(Paths.get(inputPath));
                String expectedOutput = Files.readString(Paths.get(outputPath));

                int progress = Math.min(99, (int) Math.round((tc.getOrderIndex() * 100.0) / Math.max(1, testcases.size())));
                publishEvent(task.getUserId(), submission, JudgeEventType.STATUS_CHANGED, progress);

                var execCmd = strategy.buildExecuteCmd(sourceCode, fileId, inputContent, prob.getTimeLimit(),
                        prob.getMemoryLimit());
                var execResponse = goJudgeClient.run(GoJudgeRequest.builder().cmd(List.of(execCmd)).build()).get(0);

                if (!"Accepted".equals(execResponse.getStatus())) {
                    submission.setStatus(mapStatus(execResponse.getStatus()));
                    submission.setErrorMessage(
                            "Failed on testcase " + tc.getOrderIndex() + " (" + execResponse.getStatus() + ")");
                    allPassed = false;
                    continue;
                }

                String userOutput = execResponse.getFiles().get("stdout");
                if (!isAccepted(userOutput, expectedOutput)) {
                    submission.setStatus(SubmissionStatus.WRONG_ANSWER);
                    submission.setErrorMessage("Wrong Answer on testcase " + tc.getOrderIndex());
                    allPassed = false;
                    continue;
                }
//                passedCount++;
                score += tc.getScore();

                if (execResponse.getTime() != null && execResponse.getTime() > maxTimeNs)
                    maxTimeNs = execResponse.getTime();
                if (execResponse.getMemory() != null && execResponse.getMemory() > maxMemoryBytes)
                    maxMemoryBytes = execResponse.getMemory();
            }

            submission.setTimePassed(maxTimeNs / 1000000L); // Convert ns to ms
            submission.setMemoryPassed(maxMemoryBytes / 1024L); // Convert Bytes to KB
            submission.setScore(score);

            if (allPassed) {
                submission.setStatus(SubmissionStatus.ACCEPTED);
                submission.setErrorMessage(null);
            }

            submissionRepository.save(submission);
            log.info("Finished judging submission {}, final status: {}", submission.getId(), submission.getStatus());
            publishEvent(task.getUserId(), submission, JudgeEventType.FINALIZED, 100);
            publishInternalEvent(task, submission);

        } catch (Exception e) {
            log.error("Internal Error judging submission {}", submission.getId(), e);
            finalizeSubmission(task, submission, SubmissionStatus.SYSTEM_ERROR,
                    "Judge Engine crashed: " + e.getMessage(), 0.0);
        }
    }

    private void finalizeSubmission(JudgeTask task, Submission submission, SubmissionStatus status,
                                    String errorMessage, Double score) {
        submission.setStatus(status);
        submission.setErrorMessage(errorMessage);
        submission.setScore(score);
        submissionRepository.save(submission);
        publishEvent(task.getUserId(), submission, JudgeEventType.FINALIZED, 100);
        publishInternalEvent(task, submission);
    }

    private String extractCompileError(GoJudgeResponse response) {
        if (response == null) {
            return "Compilation failed";
        }
        if (response.getFiles() != null && response.getFiles().get("stderr") != null) {
            return response.getFiles().get("stderr");
        }
        return response.getError() != null ? response.getError() : "Compilation failed";
    }

    private void publishEvent(String userId, Submission submission,
                              JudgeEventType eventType, Integer progress) {
        submissionPublisher.publish(SubmissionPublisher.buildData(
                submission.getId(),
                userId,
                eventType,
                submission.getStatus(),
                submission.getTimePassed(),
                submission.getMemoryPassed(),
                submission.getErrorMessage(),
                progress
        ));
    }

    private void publishInternalEvent(JudgeTask task, Submission submission) {
        var internalEvent = new SubmissionJudgedEvent(
                submission.getId(),
                submission.getUser().getId(),
                submission.getProblem().getId(),
                task.getContestId(),
                submission.getStatus(),
                submission.getMemoryPassed(),
                submission.getTimePassed(),
                ContestMode.OI
        );

        applicationEventPublisher.publishEvent(internalEvent);
    }

    private SubmissionStatus mapStatus(String goJudgeStatus) {
        if (goJudgeStatus == null)
            return SubmissionStatus.SYSTEM_ERROR;
        return switch (goJudgeStatus) {
            case "Time Limit Exceeded" -> SubmissionStatus.TIME_LIMIT_EXCEEDED;
            case "Memory Limit Exceeded" -> SubmissionStatus.MEMORY_LIMIT_EXCEEDED;
            case "Run Time Error" -> SubmissionStatus.RUNTIME_ERROR;
            default -> SubmissionStatus.SYSTEM_ERROR;
        };
    }

    private boolean isAccepted(String userOutput, String expectedOutput) {
        if (userOutput == null || expectedOutput == null)
            return false;

        String[] userLines = userOutput.split("\\r?\\n");
        String[] expectedLines = expectedOutput.split("\\r?\\n");

        int uIndex = userLines.length - 1;
        int eIndex = expectedLines.length - 1;

        while (uIndex >= 0 && userLines[uIndex].trim().isEmpty())
            uIndex--;
        while (eIndex >= 0 && expectedLines[eIndex].trim().isEmpty())
            eIndex--;

        if (uIndex != eIndex)
            return false;

        for (int i = 0; i <= uIndex; i++) {
            if (!userLines[i].stripTrailing().equals(expectedLines[i].stripTrailing())) {
                return false;
            }
        }
        return true;
    }

    private Problem getProblemById(String id) {
        return problemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND));
    }
}
