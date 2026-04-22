package com.doanforces.modules.judge.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class GoJudgeRequest {
    private List<GoJudgeCmd> cmd;
}
