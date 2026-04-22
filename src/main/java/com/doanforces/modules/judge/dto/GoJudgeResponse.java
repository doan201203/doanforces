package com.doanforces.modules.judge.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@NoArgsConstructor
public class GoJudgeResponse {
    private String status; // Accepted, Time Limit Exceeded, Memory Limit Exceeded...
    private String error;
    private Integer exitStatus;
    private Long time;
    private Long runTime;
    private Long memory;
    private Map<String, String> files;
    private Map<String, String> fileIds;
}
