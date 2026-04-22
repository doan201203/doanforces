package com.doanforces.modules.contest.service;

import com.doanforces.common.enums.*;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.config.RabbitMqConfig;
import com.doanforces.modules.contest.dto.*;
import com.doanforces.modules.contest.entity.*;
import com.doanforces.modules.contest.enums.ContestStatus;
import com.doanforces.modules.contest.mapper.ContestMapper;
import com.doanforces.modules.contest.repository.*;
import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.problem.repository.ProblemRepository;
import com.doanforces.modules.submission.dto.*;
import com.doanforces.modules.submission.mapper.SubmissionMapper;
import com.doanforces.modules.submission.repository.SubmissionRepository;
import com.doanforces.modules.submission.websocket.SubmissionPublisher;
import com.doanforces.modules.user.entity.User;
import com.doanforces.modules.user.repository.UserRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContestService {

        private final ContestRepository contestRepository;
        private final ContestMapper contestMapper;
        private final UserRepository userRepository;
        private final ContestProblemRepository contestProblemRepository;
        private final ProblemRepository problemRepository;
        private final ContestRegistrationRepository contestRegistrationRepository;
        private final SubmissionMapper submissionMapper;
        private final SubmissionRepository submissionRepository;
        private final RabbitTemplate rabbitTemplate;
        private final ContestScoringService contestScoringService;
        private final ContestStandingRepository contestStandingRepository;
        private final SubmissionPublisher submissionPublisher;

        public ContestService(
                        ContestRepository contestRepository,
                        ContestMapper contestMapper,
                        UserRepository userRepository,
                        ContestProblemRepository contestProblemRepository,
                        ProblemRepository problemRepository,
                        ContestRegistrationRepository contestRegistrationRepository, SubmissionMapper submissionMapper,
                        SubmissionRepository submissionRepository, RabbitTemplate rabbitTemplate,
                        ContestScoringService contestScoringService,
                        ContestStandingRepository contestStandingRepository, SubmissionPublisher submissionPublisher) {
                this.contestRepository = contestRepository;
                this.contestMapper = contestMapper;
                this.userRepository = userRepository;
                this.contestProblemRepository = contestProblemRepository;
                this.problemRepository = problemRepository;
                this.contestRegistrationRepository = contestRegistrationRepository;
                this.submissionMapper = submissionMapper;
                this.submissionRepository = submissionRepository;
                this.rabbitTemplate = rabbitTemplate;
                this.contestScoringService = contestScoringService;
                this.contestStandingRepository = contestStandingRepository;
                this.submissionPublisher = submissionPublisher;
        }

        public Page<ContestResponse> getAll(Pageable pageable, CustomUserDetails user) {
                var response = contestRepository.findByIsPrivate(false, pageable).map(contestMapper::toResponse);
                var contestIds = response.map(ContestResponse::getId).toList();

                var problemCount = contestProblemRepository.getProblemCount(contestIds)
                        .stream()
                        .collect(Collectors.toMap(
                                ProblemCountProjection::getContestId,
                                ProblemCountProjection::getProblemCount
                        ));
                var participantCount = contestRegistrationRepository.getParticipants(contestIds)
                        .stream()
                        .collect(Collectors.toMap(
                                ParticipantCountProjection::getContestId,
                                ParticipantCountProjection::getParticipantCount
                        ));

                return response.map(
                        x -> {
                            x.setParticipantCount(participantCount.getOrDefault(x.getId(), 0L));
                            x.setProblemCount(problemCount.getOrDefault(x.getId(), 0L));
                            boolean isRegistered = false;
                            if (user != null) {
                                    isRegistered = contestRegistrationRepository.existsByContestIdAndUserId(x.getId(), user.getId());
                            }
                            x.setRegistered(isRegistered);
                            return x;
                        }
                );

        }

        @Transactional
        public ContestResponse createContest(CustomUserDetails user, CreateContestRequest request) {
                var contest = contestMapper.toContest(request);
                var usr = getUserById(user.getId());
                contest.setAuthor(usr);

                return contestMapper.toResponse(contestRepository.save(contest));
        }

        @Transactional(readOnly = true)
        public ContestDetailResponse getContest(String contestId, CustomUserDetails user) {
                Contest contest = contestRepository.findById(contestId)
                                .orElseThrow(() -> new BusinessException(ContestErrorCode.CONTEST_NOT_FOUND));

                List<ContestProblem> problems = contestProblemRepository.findByContestIdOrderByDisplayIdAsc(contestId);
                List<ContestProblemResponse> problemResponses = problems.stream()
                                .map(cp -> new ContestProblemResponse(
                                                cp.getId(),
                                                cp.getProblem().getId(),
                                                cp.getDisplayId(),
                                                cp.getProblem().getTitle(),
                                                cp.getScoreWeight()))
                                .collect(Collectors.toList());

                boolean isRegistered = false;
                if (user != null) {
                        isRegistered = contestRegistrationRepository.existsByContestIdAndUserId(contestId,
                                        user.getId());
                }

                return new ContestDetailResponse(
                                contestMapper.toResponse(contest),
                                problemResponses,
                                isRegistered);
        }

        @Transactional
        public ContestProblemResponse addProblemToContest(CustomUserDetails user, String contestId,
                        ContestProblemRequest request) {
                Contest contest = contestRepository.findById(contestId)
                                .orElseThrow(() -> new BusinessException(ContestErrorCode.CONTEST_NOT_FOUND));

                // Check author
                var usr = getUserById(user.getId());
                if (!contest.getAuthor().getId().equals(usr.getId())) {
                        throw new BusinessException(AuthErrorCode.ACCESS_DENIED);
                }

                Problem problem = problemRepository.findById(request.problemId())
                                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND));

                if (contestProblemRepository.existsByContestIdAndProblemId(contestId, problem.getId())) {
                        throw new BusinessException(ContestErrorCode.CONTEST_PROBLEM_ALREADY_EXISTS);
                }

                if (contestProblemRepository.existsByContestIdAndDisplayId(contestId, request.displayId())) {
                        throw new BusinessException(ContestErrorCode.DISPLAY_ID_ALREADY_EXISTS);
                }

                ContestProblem cp = ContestProblem.builder()
                                .contest(contest)
                                .problem(problem)
                                .displayId(request.displayId())
                                .scoreWeight(request.score())
                                .build();

                cp = contestProblemRepository.save(cp);
                return new ContestProblemResponse(cp.getId(), problem.getId(), request.displayId(), problem.getTitle(),
                                request.score());
        }

        @Transactional
        public ContestRegistrationResponse registerContest(CustomUserDetails user, String contestId) {
                Contest contest = contestRepository.findById(contestId)
                                .orElseThrow(() -> new BusinessException(ContestErrorCode.CONTEST_NOT_FOUND));

                var usr = getUserById(user.getId());

                if (contestRegistrationRepository.existsByContestIdAndUserId(contestId, usr.getId())) {
                        throw new BusinessException(ContestErrorCode.CONTEST_ALREADY_REGISTERED);
                }

                ContestRegistration reg = ContestRegistration.builder()
                                .contest(contest)
                                .user(usr)
                                .isOfficial(true)
                                .build();

                ContestStanding standing = ContestStanding.builder()
                                .contest(contest)
                                .user(usr)
                                .build();

                contestStandingRepository.save(standing);
                contestRegistrationRepository.save(reg);

                return new ContestRegistrationResponse(contestId, user.getUsername(), true);
        }

        @Transactional
        public SubmissionResponse submitCode(CustomUserDetails user, String contestId, String displayId,
                        SubmitCodeRequest request) {

                var timeSubmit = Instant.now();
                var usr = getUserById(user.getId());

                if (contestRegistrationRepository.findByContestIdAndUserId(contestId, usr.getId()).isEmpty()) {
                        throw new BusinessException(AuthErrorCode.ACCESS_DENIED);
                }

                var contestProblem = contestProblemRepository.findByContestIdAndDisplayId(contestId, displayId)
                                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND));
                var submission = submissionMapper.toSubmission(request);
                submission.setProblem(contestProblem.getProblem());
                submission.setUser(usr);

                if (!(timeSubmit.isBefore(contestProblem.getContest().getEndTime())
                                && timeSubmit.isAfter(contestProblem.getContest().getStartTime()))) {
                        throw new BusinessException(ContestErrorCode.SUBMISSION_OUT_OF_CONTEST_TIME);
                }

                var savedSubmission = submissionRepository.save(submission);

                JudgeTask judgeTask = JudgeTask.builder()
                                .contestId(contestId)
                                .sourceCode(request.getSourceCode())
                                .userId(usr.getId())
                                .language(request.getLanguage())
                                .timeLimit(contestProblem.getProblem().getTimeLimit())
                                .memoryLimit(contestProblem.getProblem().getMemoryLimit())
                                .submissionId(savedSubmission.getId())
                                .problemId(contestProblem.getProblem().getId())
                                .build();

                submissionPublisher.publish(
                                new JudgePublisherDTO(
                                                savedSubmission.getId(),
                                                usr.getId(),
                                                JudgeEventType.QUEUED,
                                                SubmissionStatus.PENDING,
                                                null,
                                                null,
                                                null,
                                                0));

                rabbitTemplate.convertAndSend(RabbitMqConfig.JUDGE_EXCHANGE, RabbitMqConfig.JUDGE_ROUTING_KEY,
                                judgeTask);

                return submissionMapper.toResponse(savedSubmission);
        }

        @Async
        @EventListener
        @Transactional
        public void handleSubmissionJudged(SubmissionJudgedEvent event) {
                if (event.contestId() != null)
                        contestScoringService.updateRank(event);
        }

        @Transactional(readOnly = true)
        public Page<ContestStandingResponse> getContestStanding(String id, Pageable pageable) {

                var contestStanding = contestStandingRepository.findByContestIdOrderByScoreDescAcceptedCountDesc(id,
                                pageable);

                return contestStanding.map(standing -> {

                        List<ContestStandingDetailResponse> standingDetailResponses = standing
                                        .getContestStandingDetails()
                                        .stream().map(this::buildStandingDetailResponse).toList();

                        return new ContestStandingResponse(
                                        id,
                                        standing.getUser().getUsername(),
                                        standing.getScore(),
                                        standingDetailResponses);
                });
        }

        @Transactional(readOnly = true)
        public List<ContestStandingDetailResponse> getMySubmission(String contestId, CustomUserDetails user) {

                var usr = getUserById(user.getId());
                var contestStanding = contestStandingRepository.findByContestIdAndUserId(contestId, usr.getId())
                                .orElseThrow(() -> new BusinessException(ContestErrorCode.USER_NOT_IN_CONTEST));

                return contestStanding.getContestStandingDetails()
                                .stream().map(this::buildStandingDetailResponse).toList();
        }

        private ContestStandingDetailResponse buildStandingDetailResponse(ContestStandingDetail detail) {
                return new ContestStandingDetailResponse(
                                detail.getContestStanding().getId(),
                                detail.getDisplayId(),
                                detail.getScore(),
                                detail.isAccepted(),
                                detail.getSubmissionCount());
        }

        @Transactional(readOnly = true)
        public List<ContestMyRegistrationResponse> getMyRegistrations(CustomUserDetails user) {
                var usr = getUserById(user.getId());

                return contestRegistrationRepository.findByUserIdOrderByCreatedAtDesc(usr.getId())
                                .stream()
                                .map(reg -> new ContestMyRegistrationResponse(
                                                reg.getContest().getId(),
                                                reg.getContest().getTitle(),
                                                reg.getContest().getStartTime(),
                                                reg.getContest().getEndTime(),
                                                reg.getContest().isPrivate(),
                                                reg.isOfficial()))
                                .toList();
        }

        @Transactional(readOnly = true)
        public ContestStandingDetailResponse getMyProblemStatus(String contestId, String displayId,
                        CustomUserDetails user) {
                var usr = getUserById(user.getId());

                var standing = contestStandingRepository.findByContestIdAndUserId(contestId, usr.getId())
                                .orElseThrow(() -> new BusinessException(ContestErrorCode.USER_NOT_IN_CONTEST));

                var detail = standing.getContestStandingDetails()
                                .stream()
                                .filter(item -> item.getDisplayId().equals(displayId))
                                .findFirst();

                return detail.map(this::buildStandingDetailResponse).orElseGet(() -> new ContestStandingDetailResponse(
                                standing.getId(),
                                displayId,
                                0.0,
                                false,
                                0));

        }

        private User getUserById(String id) {
                return userRepository.getReferenceById(id);
        }
}
