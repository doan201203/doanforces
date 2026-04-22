package com.doanforces.modules.problem.dto;

import java.util.List;

import lombok.Data;

@Data
public class ProblemResponse {
    public String id;
    public String title;
    public String content;
    public String inputDescription;
    public String outputDescription;
    public Long difficulty;
    public Long timeLimit;
    public Long memoryLimit;
    public List<String> problemTags;
    public boolean isPrivate;
    public String createdBy;
    public String createdAt;
    public String updatedAt;
    public String status;
    public ProblemStats problemStats;
}