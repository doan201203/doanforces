package com.doanforces.modules.submission.service;

import com.doanforces.common.enums.*;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.common.websocket.Event;
import com.doanforces.common.websocket.EventPublisher;
import com.doanforces.config.RabbitMqConfig;
import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.problem.repository.ProblemRepository;
import com.doanforces.modules.submission.dto.*;
import com.doanforces.modules.submission.entity.Submission;
import com.doanforces.modules.submission.mapper.SubmissionMapper;
import com.doanforces.modules.submission.repository.SubmissionRepository;
import com.doanforces.modules.submission.specification.SubmissionSpecification;
import com.doanforces.modules.submission.websocket.SubmissionPublisher;
import com.doanforces.modules.user.repository.UserRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SubmissionService {

    private final UserRepository userRepository;
    private final SubmissionMapper submissionMapper;
    private final RabbitTemplate rabbitTemplate;
    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final SubmissionPublisher submissionPublisher;
    private final EventPublisher<SubmissionResponse> eventPublisher;
    public SubmissionService(UserRepository userRepository,
                             SubmissionMapper submissionMapper, RabbitTemplate rabbitTemplate,
                             SubmissionRepository submissionRepository, ProblemRepository problemRepository,
                             SubmissionPublisher submissionPublisher, EventPublisher<SubmissionResponse> eventPublisher) {
        this.userRepository = userRepository;
        this.submissionMapper = submissionMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.submissionRepository = submissionRepository;
        this.problemRepository = problemRepository;
        this.submissionPublisher = submissionPublisher;
        this.eventPublisher = eventPublisher;
    }

    public Submission submitCode(CustomUserDetails user, SubmitCodeRequest request) {
        var usr = userRepository.getReferenceById(user.getId());
        var prob = getProblemById(request.getProblemId());

        var submission = submissionMapper.toSubmission(request);
        submission.setProblem(prob);
        submission.setUser(usr);

        var savedSubmission = submissionRepository.save(submission);

        var judgeTask = JudgeTask.builder()
                .submissionId(savedSubmission.getId())
                .userId(usr.getId())
                .problemId(prob.getId())
                .language(submission.getLanguage())
                .sourceCode(submission.getSourceCode())
                .timeLimit(prob.getTimeLimit())
                .memoryLimit(prob.getMemoryLimit())
                .build();

        submissionPublisher.publish(SubmissionPublisher.buildData(
                savedSubmission.getId(),
                usr.getId(),
                JudgeEventType.QUEUED,
                savedSubmission.getStatus(),
                savedSubmission.getTimePassed(),
                savedSubmission.getMemoryPassed(),
                savedSubmission.getErrorMessage(),
                0));

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.JUDGE_EXCHANGE,
                RabbitMqConfig.JUDGE_ROUTING_KEY,
                judgeTask);

        eventPublisher.publish(new Event<SubmissionResponse>(
                EventType.SUBMISSION_CREATED,
                submissionMapper.toResponse(savedSubmission)
        ));

        return savedSubmission;
    }

    public Submission getSubmission(String id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(SubmissionErrorCode.SUBMISSION_NOT_FOUND));
    }

    public List<ProblemAcceptedRateProjection> getAcceptedRate(List<String> problemIds, SubmissionStatus status) {
        return submissionRepository.getAcceptedRate(problemIds, status, null);
    }

    public Page<SubmissionResponse> getSubmissions(String problemId, boolean me, String language, String status, CustomUserDetails user, Pageable pageable) {

        Specification<Submission> spec = (root, query, cb) -> cb.conjunction();
        if (!ObjectUtils.isEmpty(problemId))
            spec = spec.and(SubmissionSpecification.hasProblemId(problemId));
        if (me) {
            spec = spec.and(SubmissionSpecification.hasUserId(user.getId()));
        }
        if (StringUtils.hasText(language)) {
            spec = spec.and(SubmissionSpecification.hasLanguage(Language.valueOf(language)));
        }
        if (StringUtils.hasText(status)) {
            spec = spec.and(SubmissionSpecification.hasStatus(SubmissionStatus.valueOf(status)));
        }

        var res = submissionRepository.findAll(spec, pageable);
        return res.map(x -> {
            return new SubmissionResponse(
                    x.getId(),
                    x.getUser().getId(),
                    x.getUser().getUsername(),
                    x.getProblem().getId(),
                    x.getLanguage(),
                    null,
                    x.getStatus(),
                    x.getTimePassed(),
                    x.getMemoryPassed(),
                    x.getErrorMessage(),
                    x.getCreatedAt()
            );
        });
    }

    private Problem getProblemById(String id) {
        return problemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND));
    }


}
