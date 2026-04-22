package com.doanforces.modules.submission.mapper;

import com.doanforces.modules.submission.dto.SubmissionResponse;
import com.doanforces.modules.submission.dto.SubmitCodeRequest;
import com.doanforces.modules.submission.entity.Submission;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
public interface SubmissionMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Submission toSubmission(SubmitCodeRequest request);
    @Mapping(target = "problemId", source = "problem.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "sourceCode", ignore = true)
    SubmissionResponse toResponse(Submission submission);
}
