package com.doanforces.modules.judge.strategy;

import com.doanforces.common.enums.Language;
import com.doanforces.modules.judge.dto.GoJudgeCmd;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PythonStrategy implements LanguageStrategy {

    private static final String FILE_NAME = "solution.py";

    @Override
    public Language getLanguage() {
        return Language.PYTHON;
    }

    @Override
    public GoJudgeCmd buildCompileCmd(String sourceCode) {
        // Python is interpreted, so no compilation step needed.
        return null;
    }

    @Override
    public GoJudgeCmd buildExecuteCmd(String sourceCode, String compiledFileId, String inputContent, Long timeLimit,
            Long memoryLimit) {
        Map<String, Object> copyIn = new HashMap<>();
        copyIn.put(FILE_NAME, Map.of("content", sourceCode));

        return GoJudgeCmd.builder()
                .args(Arrays.asList("/usr/bin/python3", FILE_NAME))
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
