package com.doanforces.modules.judge.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class GoJudgeCmd {
    private List<String> args;
    private List<String> env;
    private List<Map<String, Object>> files;
    private Long cpuLimit;
    private Long clockLimit;
    private Long memoryLimit;
    private Long procLimit;
    private Map<String, Object> copyIn;
    private List<String> copyOut;
    private List<String> copyOutCached;
    private List<String> copyOutDir;
}
