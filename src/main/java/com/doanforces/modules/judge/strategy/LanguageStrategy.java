package com.doanforces.modules.judge.strategy;

import com.doanforces.common.enums.Language;
import com.doanforces.modules.judge.dto.GoJudgeCmd;

public interface LanguageStrategy {

    Language getLanguage();

    /**
     * Prepare the command to compile the code.
     * Return null if the language is interpreted (no compilation needed).
     */
    GoJudgeCmd buildCompileCmd(String sourceCode);

    /**
     * Prepare the command to execute the code.
     * 
     * @param sourceCode     the user's source code
     * @param compiledFileId the fileId from go-judge cached files (if compiled)
     * @param inputContent   the raw string of the testcase input (.in file)
     * @param timeLimit      memory limit in milliseconds
     * @param memoryLimit    memory limit in KB
     */
    GoJudgeCmd buildExecuteCmd(String sourceCode, String compiledFileId, String inputContent, Long timeLimit,
            Long memoryLimit);
}
