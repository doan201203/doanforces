package com.doanforces.modules.problem.service;

import com.doanforces.common.enums.JobStatus;
import com.doanforces.common.enums.ProblemErrorCode;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.exception.storage.LocalStorageException;
import com.doanforces.common.service.StorageService;
import com.doanforces.modules.problem.dto.JobStatusDTO;
import com.doanforces.modules.problem.dto.TestCaseTask;
import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.problem.entity.TestCase;
import com.doanforces.modules.problem.repository.ProblemRepository;
import com.doanforces.modules.problem.repository.TestCaseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Path;
import java.util.*;

@Service
@Slf4j(topic = "TESTCASE-SERVICE")
public class TestCaseService {

    private final TestCaseRepository testCaseRepository;
    private final ProblemRepository problemRepository;
    private final ProblemService problemService;
    private final StorageService storageService;
    private final JobStatusCacheService jobStatusCacheService;

    @Value("${app.problem.testcase-dir:/home/truongdoan/problems}")
    private String testcaseBaseDir;

    public TestCaseService(TestCaseRepository testCaseRepository, ProblemRepository problemRepository,
                           ProblemService problemService, StorageService storageService, JobStatusCacheService jobStatusCacheService) {
        this.testCaseRepository = testCaseRepository;
        this.problemRepository = problemRepository;
        this.problemService = problemService;
        this.storageService = storageService;
        this.jobStatusCacheService = jobStatusCacheService;
    }

    @RabbitListener(queues = "testcase.queue")
    @Transactional
    public void handlerTestcaseUploaded(TestCaseTask event) {

        log.info("Begin process testcase for problem {}, zip at {}", event.problemId(), event.rawTestCasePath());
        try {
            var problem = getProblemById(event.problemId());
            var jobId = event.jobId();
            jobStatusCacheService.saveStatus(jobId, JobStatus.PROCESSING, "Unzip...");
            var rawFiles = storageService.unzip(Path.of(event.rawTestCasePath()));
            jobStatusCacheService.saveStatus(jobId, JobStatus.PROCESSING, "Processing");

            // 1. Pair .in and .out files by name stem
            var pairs = pairTestCaseFiles(jobId, rawFiles);
            if (pairs == null || pairs.isEmpty()) {
                jobStatusCacheService.saveStatus(event.jobId(), JobStatus.FAILED, "No valid .in/.out pairs found");
                log.warn("No valid .in/.out pairs found for problem {}", event.problemId());
                return;
            }

            // 2. Prepare target directory
            String targetDir = testcaseBaseDir + "/problem_" + event.problemId();
            Path targetPath = Path.of(targetDir);
            storageService.deleteRecursive(targetPath);
            storageService.createDirectories(targetPath);

            // 3. Save files with clean naming and persist TestCase entities
            persistTestCases(problem, pairs, targetDir);

            log.info("Successfully processed {} testcase pairs for problem {}", pairs.size(), event.problemId());
            jobStatusCacheService.saveStatus(jobId, JobStatus.SUCCESS, "Testcase have been update");
        } catch (LocalStorageException e) {
            jobStatusCacheService.saveStatus(event.jobId(), JobStatus.FAILED, e.getMessage());
        } finally {
            cleanupTempFile(event.rawTestCasePath());
        }
    }

    /**
     * Pairs .in and .out files by their name stem.
     * E.g., "test1.in" + "test1.out" → pair("test1", inBytes, outBytes)
     *
     * Supports various naming patterns:
     * - 1.in / 1.out
     * - test01.in / test01.out
     * - sample/1.in / sample/1.out (nested in folders, already flattened by unzip)
     */
    private List<TestCasePair> pairTestCaseFiles(String jobId, List<StorageService.FileRecord> files) {

        Map<String, byte[]> inputFiles = new LinkedHashMap<>();
        Map<String, byte[]> outputFiles = new LinkedHashMap<>();

        for (StorageService.FileRecord file : files) {
            String name = file.filename();
            String stem = getNameStem(name);

            if (name.endsWith(".in")) {
                inputFiles.put(stem, file.fileBytes());
            } else if (name.endsWith(".out")) {
                outputFiles.put(stem, file.fileBytes());
            }
        }

        // Match pairs: only include stems that have BOTH .in and .out
        List<TestCasePair> pairs = new ArrayList<>();
        for (String stem : inputFiles.keySet()) {
            if (outputFiles.containsKey(stem)) {
                pairs.add(new TestCasePair(stem, inputFiles.get(stem), outputFiles.get(stem)));
            } else {
                jobStatusCacheService.saveStatus(jobId, JobStatus.FAILED, "No matching output file for input %s".formatted(stem));
                log.warn("Orphan input file: {}.in (no matching .out)", stem);
                return null;
            }
        }

        // Log orphan output files
        for (String stem : outputFiles.keySet()) {
            if (!inputFiles.containsKey(stem)) {
                jobStatusCacheService.saveStatus(jobId, JobStatus.FAILED, "No matching input file for output %s".formatted(stem));
                log.warn("Orphan output file: {}.out (no matching .in)", stem);
                return null;
            }
        }

        // Sort naturally: numeric stems first (1, 2, 10), then alphabetically
        pairs.sort(Comparator.comparing(TestCasePair::stem, TestCaseService::naturalCompare));
        return pairs;
    }

    /**
     * Extracts name stem: "test01.in" → "test01", "1.out" → "1"
     */
    private String getNameStem(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(0, lastDot) : filename;
    }

    /**
     * Natural sort: "2" < "10" (numeric), "a1" < "a2" (alphanumeric)
     */
    private static int naturalCompare(String a, String b) {
        try {
            return Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
        } catch (NumberFormatException e) {
            return a.compareToIgnoreCase(b);
        }
    }

    /**
     * Saves files to disk with clean sequential naming and persists TestCase
     * entities.
     */
    @Transactional
    protected void persistTestCases(Problem problem, List<TestCasePair> pairs, String targetDir) {

        // Clear old testcases
        testCaseRepository.deleteAllByProblem(problem);
        problem.getTestCases().clear();

        List<TestCase> testCases = new ArrayList<>();

        for (int i = 0; i < pairs.size(); i++) {
            TestCasePair pair = pairs.get(i);
            int order = i + 1;

            // Save with clean naming: 1.in, 1.out, 2.in, 2.out, ...
            String inputFileName = order + ".in";
            String outputFileName = order + ".out";

            storageService.save(targetDir, inputFileName, pair.inputBytes());
            storageService.save(targetDir, outputFileName, pair.outputBytes());

            TestCase testCase = TestCase.builder()
                    .problem(problem)
                    .inputFile(inputFileName)
                    .outputFile(outputFileName)
                    .orderIndex(order)
                    .isSample(order <= 2) // First 2 testcases are treated as samples
                    .build();

            testCases.add(testCase);
        }

        testCaseRepository.saveAll(testCases);

        // Update problem with testcase path and make it public (testcases ready)
        problem.setTestCasePath(targetDir);
        problem.setPrivate(false);
        problemRepository.save(problem);

        log.info("Persisted {} testcases for problem {} at {}", testCases.size(), problem.getId(), targetDir);
    }

    private void cleanupTempFile(String path) {
        try {
            var tempFile = new File(path);
            if (tempFile.exists()) {
                tempFile.delete();
            }
        } catch (Exception e) {
            log.warn("Failed to clean up temp file: {}", path);
        }
    }

    private Problem getProblemById(String id) {
        return problemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProblemErrorCode.PROBLEM_NOT_FOUND));
    }

    private record TestCasePair(String stem, byte[] inputBytes, byte[] outputBytes) {
    }
}
