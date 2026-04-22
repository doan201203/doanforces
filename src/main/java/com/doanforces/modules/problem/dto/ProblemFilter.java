package com.doanforces.modules.problem.dto;

import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter @Setter
public class ProblemFilter {

    private String title;

    private List<String> tags;
}
