package com.doanforces.modules.problem.service;

import com.doanforces.common.constant.RedisConstants;
import com.doanforces.common.enums.JobStatus;
import com.doanforces.common.service.BaseRedisService;
import com.doanforces.modules.problem.dto.JobStatusDTO;
import org.springframework.stereotype.Service;

@Service
public class JobStatusCacheService {
    private final BaseRedisService baseRedisService;

    public JobStatusCacheService(BaseRedisService baseRedisService) {
        this.baseRedisService = baseRedisService;
    }

    public void saveStatus(String jobId, JobStatus status, String message) {
        String key = RedisConstants.JOB_TESTCASE_PREFIX + jobId;
        JobStatusDTO dto = new JobStatusDTO(jobId, status, message);

        baseRedisService.set(key, dto, RedisConstants.JOB_STATUS_TTL);
    }

    public JobStatusDTO getStatus(String jobId) {
        String key = RedisConstants.JOB_TESTCASE_PREFIX + jobId;
        return baseRedisService.get(key, JobStatusDTO.class);
    }
}
