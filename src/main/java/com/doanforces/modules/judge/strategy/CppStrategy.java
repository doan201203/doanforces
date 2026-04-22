package com.doanforces.modules.judge.strategy;

import com.doanforces.common.enums.Language;
import com.doanforces.modules.judge.dto.GoJudgeCmd;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class CppStrategy implements LanguageStrategy {

    private static final String FILE_NAME = "main.cpp";
    private static final String BINARY_NAME = "main";

    @Override
    public Language getLanguage() {
        return Language.CPP;
    }

    @Override
    public GoJudgeCmd buildCompileCmd(String sourceCode) {
        Map<String, Object> copyIn = new HashMap<>();
        copyIn.put(FILE_NAME, Map.of("content", sourceCode));

        return GoJudgeCmd.builder()
                .args(Arrays.asList("/usr/bin/g++", FILE_NAME, "-o", BINARY_NAME, "-O2", "-std=c++17"))
                .env(List.of("PATH=/usr/bin:/bin"))
                .files(Arrays.asList(
                        Map.of("content", ""), // stdin
                        Map.of("name", "stdout", "max", 10240),
                        Map.of("name", "stderr", "max", 10240)))
                .cpuLimit(5000000000L) // 5s compilation limit
                .memoryLimit(512 * 1024 * 1024L) // 256MB compilation
                .copyIn(copyIn)
                .copyOutCached(List.of(BINARY_NAME))
                .procLimit(50L)
                .build();
    }

    @Override
    public GoJudgeCmd buildExecuteCmd(String sourceCode, String compiledFileId, String inputContent, Long timeLimit,
            Long memoryLimit) {
        Map<String, Object> copyIn = new HashMap<>();
        if (compiledFileId != null) {
            copyIn.put(BINARY_NAME, Map.of("fileId", compiledFileId));
        }

        return GoJudgeCmd.builder()
                .args(Arrays.asList("./" + BINARY_NAME))
                .env(List.of("PATH=/usr/bin:/bin"))
                .files(Arrays.asList(
                        Map.of("content", inputContent != null ? inputContent : ""), // stdin
                        Map.of("name", "stdout", "max", 10240),
                        Map.of("name", "stderr", "max", 10240)))
                .cpuLimit(timeLimit * 1000000L) // ms to ns
                .clockLimit(timeLimit * 3000000L) // clock limit 3x cpu
                .memoryLimit(memoryLimit * 1024L * 1024L) // KB to Bytes
                .copyIn(copyIn)
                .procLimit(50L)
                .build();
    }
}
