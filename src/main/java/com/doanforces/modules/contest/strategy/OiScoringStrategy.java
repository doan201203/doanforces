package com.doanforces.modules.contest.strategy;

import com.doanforces.common.enums.ProblemErrorCode;
import com.doanforces.common.enums.SubmissionStatus;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.modules.contest.dto.SubmissionJudgedEvent;
import com.doanforces.modules.contest.entity.ContestMode;
import com.doanforces.modules.contest.entity.ContestStanding;
import com.doanforces.modules.contest.entity.ContestStandingDetail;
import com.doanforces.modules.contest.repository.ContestProblemRepository;
import com.doanforces.modules.contest.repository.ContestRepository;
import com.doanforces.modules.contest.repository.ContestStandingDetailRepository;
import com.doanforces.modules.contest.repository.ContestStandingRepository;
import com.doanforces.modules.submission.service.SubmissionService;
import com.doanforces.modules.user.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OiScoringStrategy implements ContestScoringStrategy {

    private final SubmissionService submissionService;
    private final ContestProblemRepository contestProblemRepository;
    private final ContestStandingRepository contestStandingRepository;
    private final ContestRepository contestRepository;
    private final UserRepository userRepository;
    private final ContestStandingDetailRepository contestStandingDetailRepository;

    public OiScoringStrategy(SubmissionService submissionService, ContestProblemRepository contestProblemRepository, ContestStandingRepository contestStandingRepository, ContestRepository contestRepository, UserRepository userRepository, ContestStandingDetailRepository contestStandingDetailRepository) {
        this.submissionService = submissionService;
        this.contestProblemRepository = contestProblemRepository;
        this.contestStandingRepository = contestStandingRepository;
        this.contestRepository = contestRepository;
        this.userRepository = userRepository;
        this.contestStandingDetailRepository = contestStandingDetailRepository;
    }

    @Override
    @Transactional
    public void calculateScore(SubmissionJudgedEvent judgedEvent) {

        var user = userRepository.getReferenceById(judgedEvent.userId());

        var submission = submissionService.getSubmission(judgedEvent.submissionId());

        var contest = contestRepository.getReferenceById(judgedEvent.contestId());

        var contestProblem = contestProblemRepository
                .findByContestIdAndProblemId(judgedEvent.contestId(), judgedEvent.problemId())
                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND));

        var contestStanding = contestStandingRepository
                .findByContestIdAndUserId(judgedEvent.contestId(), judgedEvent.userId())
                .orElseGet(() -> {
                    ContestStanding newStanding = new ContestStanding();
                    newStanding.setContest(contest);
                    newStanding.setUser(user);
                    newStanding.setScore(0.0);
                    newStanding.setAcceptedCount(0);
                    return contestStandingRepository.save(newStanding);
                });

        var contestStandingDetail = contestStandingDetailRepository
                .findByContestStandingAndDisplayId(contestStanding, contestProblem.getDisplayId())
                .orElseGet(() -> {
                    ContestStandingDetail newDetail = new ContestStandingDetail();
                    newDetail.setContestStanding(contestStanding);
                    newDetail.setDisplayId(contestProblem.getDisplayId());
                    newDetail.setScore(0.0);
                    newDetail.setAccepted(false);
                    newDetail.setSubmissionCount(0);
                    return newDetail;
                });

        contestStanding.setContest(contest);
        contestStanding.setUser(user);

        Double oldScore = contestStandingDetail.getScore();
        contestStandingDetail.setScore(Math.max(submission.getScore(), contestStandingDetail.getScore()));

        boolean wasAccepted = false;
        if (!contestStandingDetail.isAccepted()) {
            wasAccepted = submission.getStatus() == SubmissionStatus.ACCEPTED;
            contestStandingDetail.setAccepted(wasAccepted);
            contestStandingDetail.setSubmissionCount(contestStandingDetail.getSubmissionCount() + 1);
        }

        if (wasAccepted)
            contestStanding.setAcceptedCount(contestStanding.getAcceptedCount() + 1);

        contestStanding.setScore(contestStanding.getScore() - oldScore + contestStandingDetail.getScore());

        contestStandingRepository.save(contestStanding);
        contestStandingDetailRepository.save(contestStandingDetail);
    }

    @Override
    public ContestMode getContestMode() {
        return ContestMode.OI;
    }
}
