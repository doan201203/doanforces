package com.doanforces.modules.problem.mapper;

import com.doanforces.modules.problem.dto.CreateProblemRequest;
import com.doanforces.modules.problem.dto.ProblemResponse;
import com.doanforces.modules.problem.dto.UpdateProblemRequest;
import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.problem.entity.Tag;
import org.mapstruct.*;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface ProblemMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "inputDescription", source = "inputDesc")
    @Mapping(target = "outputDescription", source = "outputDesc")
    Problem toProblem(CreateProblemRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "testCasePath", ignore = true)
    @Mapping(target = "problemTags", ignore = true)
    @Mapping(target = "testCases", ignore = true)
    @Mapping(target = "inputDescription", source = "inputDesc")
    @Mapping(target = "outputDescription", source = "outputDesc")
    void updateProblem(@MappingTarget Problem problem, UpdateProblemRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "isPrivate", source = "private")
    @Mapping(target = "problemTags", source = "problemTags")
    @Mapping(target = "status", ignore = true)
    ProblemResponse toResponse(Problem problem);

    default List<String> mapProblemTags(Set<Tag> problemTags) {
        if (problemTags == null) {
            return List.of();
        }
        return problemTags.stream()
                .map(Tag::getName)
                .map(Enum::name)
                .toList();
    }

    default String mapInstant(Instant instant) {
        return instant == null ? null : instant.toString();
    }
}
