package com.doanforces.modules.problem.service;

import com.doanforces.common.enums.*;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.config.RabbitMqConfig;
import com.doanforces.modules.problem.dto.*;
import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.problem.entity.Tag;
import com.doanforces.modules.problem.mapper.ProblemMapper;
import com.doanforces.modules.problem.repository.ProblemRepository;
import com.doanforces.modules.problem.repository.TagRepository;
import com.doanforces.modules.problem.specification.ProblemSpecification;
import com.doanforces.modules.submission.dto.ProblemAcceptedRateProjection;
import com.doanforces.modules.submission.repository.SubmissionRepository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j(topic = "PROBLEM-SERVICE")
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final ProblemMapper problemMapper;
    private final RabbitTemplate rabbitTemplate;
    private final JobStatusCacheService jobStatusCacheService;
    private final TagRepository tagRepository;
    private final SubmissionRepository submissionRepository;

    public ProblemService(ProblemRepository problemRepository, ProblemMapper problemMapper,
            RabbitTemplate rabbitTemplate, JobStatusCacheService jobStatusCacheService, TagRepository tagRepository,
            SubmissionRepository submissionRepository) {
        this.problemRepository = problemRepository;
        this.problemMapper = problemMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.jobStatusCacheService = jobStatusCacheService;
        this.tagRepository = tagRepository;
        this.submissionRepository = submissionRepository;
    }

    public Page<ProblemResponse> getAll(Pageable pageable, ProblemFilter filter, CustomUserDetails user) {

        Specification<Problem> spec = Specification.allOf();

        if (!CollectionUtils.isEmpty(filter.getTags()))
            spec = spec.and(ProblemSpecification.hasTag(filter.getTags()));

        if (!ObjectUtils.isEmpty(filter.getTitle()))
            spec = spec.and(ProblemSpecification.containsTitle(filter.getTitle()));

        spec = spec.and(ProblemSpecification.isPublic());

        Page<Problem> result = problemRepository.findAll(spec, pageable);

        var problemIds = result.getContent().stream().map(Problem::getId).toList();
        var problemStatus = getProblemStatus(user.getId(), problemIds, SubmissionStatus.ACCEPTED);
        var problemStatsMap = getProblemStats(problemIds, null);

        return result.map(problem -> {
            var response = problemMapper.toResponse(problem);
            response.setStatus(problemStatus.getOrDefault(problem.getId(), "NOT_SUBMITTED"));
            response.setProblemStats(problemStatsMap.get(problem.getId()));
            return response;
        });
    }

    private Map<String, ProblemStats> getProblemStats(List<String> problemIds, String userId) {
        return submissionRepository.getAcceptedRate(problemIds, SubmissionStatus.ACCEPTED, userId)
                .stream().collect(
                        Collectors.toMap(
                                ProblemAcceptedRateProjection::getProblemId,
                                p -> {
                                    return new ProblemStats(p.getAcceptedCount(), p.getTotalCount());
                                }
                        )
                );
    }

    private Map<String, String> getProblemStatus(String userId, List<String> problemIds, SubmissionStatus status) {
        return submissionRepository.getStatusByUserIdAndProblemIds(userId, problemIds, SubmissionStatus.ACCEPTED)
                .stream().collect(
                        Collectors.toMap(ProblemStatusProjection::getProblemId, ProblemStatusProjection::getStatusText));

    }

    @Transactional(readOnly = true)
    @Cacheable(value = "problem", key = "#id + '_' + #mine", unless = "#result == null")
    public ProblemResponse getProblemById(String id, boolean mine, CustomUserDetails user) {
        var problem = problemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND));
        var problemStats = getProblemStats(List.of(problem.getId()), mine ? user.getId() : null);

        var response = problemMapper.toResponse(problem);
        response.setProblemStats(problemStats.getOrDefault(problem.getId(), null));
        return response;
    }

    @Transactional
    public ProblemResponse createProblem(CreateProblemRequest request) {
        Problem problem = problemMapper.toProblem(request);
        problem.setPrivate(true);
        applyTags(problem, request.getTags());
        return problemMapper.toResponse(problemRepository.save(problem));
    }

//    @Transactional(readOnly = true)
//    public ProblemResponse getProblemById(String id) {
//        return problemMapper.toResponse(problemRepository.findById(id)
//                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND)));
//    }

    @Transactional
    @CacheEvict(value = "problem", key = "#id")
    public String updateProblemById(String id, UpdateProblemRequest request) {

        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND));

        problemMapper.updateProblem(problem, request);

        if (!CollectionUtils.isEmpty(request.tags())) {
            applyTags(problem, request.tags());
        }

        // Update testcase via RabbitMQ if new file is provided
        String jobId = null;

        if (request.rawTestCaseFile() != null && !request.rawTestCaseFile().isEmpty()) {
            jobId = UUID.randomUUID().toString();
            try {
                var tempFile = File.createTempFile("upload_" + UUID.randomUUID(), ".zip");
                request.rawTestCaseFile().transferTo(tempFile);
                rabbitTemplate.convertAndSend(
                        RabbitMqConfig.EXCHANGE_NAME,
                        RabbitMqConfig.ROUTING_KEY,
                        new TestCaseTask(jobId, problem.getId(), tempFile.getPath()));
                jobStatusCacheService.saveStatus(jobId, JobStatus.PENDING, "Received dataset, waiting for processing");

            } catch (IOException e) {
                log.error("Failed to queue testcase upload for problem {}: {}", id, e.getMessage(), e);
                throw new BusinessException(SystemErrorCode.INTERNAL_ERROR);
            }
        }

        return jobId;
    }

    private void applyTags(Problem problem, List<String> tags) {
        if (CollectionUtils.isEmpty(tags)) {
            return;
        }

        var resolvedTags = new HashSet<Tag>();
        for (String rawTag : tags) {
            var tagEnum = ProblemTagEnum.fromValue(rawTag)
                    .orElseThrow(() -> new BusinessException(ProblemErrorCode.INVALID_TAG));
            var tagEntity = tagRepository.findByName(tagEnum)
                    .orElseThrow(() -> new BusinessException(ProblemErrorCode.INVALID_TAG));
            resolvedTags.add(tagEntity);
        }

        problem.getProblemTags().clear();
        problem.getProblemTags().addAll(resolvedTags);
    }

    @Transactional
    public void deleteProblem(String id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND));
        problemRepository.delete(problem);
    }

    public JobStatusDTO getJobStatus(String jobId) {
        return jobStatusCacheService.getStatus(jobId);
    }
}
