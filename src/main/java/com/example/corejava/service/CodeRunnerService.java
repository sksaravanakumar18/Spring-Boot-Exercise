package com.example.corejava.service;

import com.example.corejava.dto.CodeSubmitResponse;
import com.example.corejava.dto.TestCaseResult;
import com.example.corejava.model.Exercise;
import com.example.corejava.model.ExerciseTestCase;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CodeRunnerService {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    public CodeSubmitResponse runCode(Exercise exercise, String code) {
        if (!code.contains("class Main")) {
            return new CodeSubmitResponse(
                    exercise.id(),
                    false,
                    "Code must declare class Main",
                    0,
                    0,
                    0,
                    List.of()
            );
        }

        Path workDir = createWorkDir();
        try {
            Path sourceFile = workDir.resolve("Main.java");
            Files.writeString(sourceFile, code, StandardCharsets.UTF_8);

            ProcessResult compileResult = runProcess(
                    new ProcessBuilder("javac", "Main.java")
                            .directory(workDir.toFile())
            );

            if (compileResult.exitCode != 0) {
                return new CodeSubmitResponse(
                        exercise.id(),
                        false,
                        compileResult.output,
                        0,
                        0,
                        0,
                        List.of()
                );
            }

            List<ExerciseTestCase> tests = exercise.testCases();
            List<TestCaseResult> results = new ArrayList<>();
            int passed = 0;

            for (ExerciseTestCase testCase : tests) {
                ProcessResult runResult = runJava(workDir, testCase.input());
                String actual = normalizeOutput(runResult.output);
                String expected = normalizeOutput(testCase.expectedOutput());
                boolean ok = runResult.exitCode == 0 && expected.equals(actual);
                if (ok) {
                    passed++;
                }
                results.add(new TestCaseResult(
                        testCase.input(),
                        expected,
                        actual,
                        ok,
                        testCase.hidden()
                ));
            }

            int score = tests.isEmpty() ? 0 : (int) Math.round((passed * 100.0) / tests.size());
            return new CodeSubmitResponse(
                    exercise.id(),
                    true,
                    "",
                    tests.size(),
                    passed,
                    score,
                    results
            );
        } catch (IOException ex) {
            return new CodeSubmitResponse(
                    exercise.id(),
                    false,
                    "Compilation error: " + ex.getMessage(),
                    0,
                    0,
                    0,
                    List.of()
            );
        } finally {
            deleteQuietly(workDir);
        }
    }

    private ProcessResult runJava(Path workDir, String input) throws IOException {
        ProcessBuilder builder = new ProcessBuilder("java", "-cp", workDir.toString(), "Main")
                .directory(workDir.toFile());
        Process process = builder.start();
        try (OutputStream outputStream = process.getOutputStream()) {
            outputStream.write(input.getBytes(StandardCharsets.UTF_8));
        }
        boolean finished;
        try {
            finished = process.waitFor(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            finished = false;
        }
        if (!finished) {
            process.destroyForcibly();
            return new ProcessResult(1, "TIMEOUT");
        }
        String output = readAll(process);
        return new ProcessResult(process.exitValue(), output);
    }

    private ProcessResult runProcess(ProcessBuilder builder) throws IOException {
        Process process = builder.start();
        boolean finished;
        try {
            finished = process.waitFor(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            finished = false;
        }
        if (!finished) {
            process.destroyForcibly();
            return new ProcessResult(1, "TIMEOUT");
        }
        String output = readAll(process);
        return new ProcessResult(process.exitValue(), output);
    }

    private String readAll(Process process) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append(System.lineSeparator());
            }
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append(System.lineSeparator());
            }
        }
        return builder.toString();
    }

    private String normalizeOutput(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\r\n", "\n").stripTrailing();
    }

    private Path createWorkDir() {
        try {
            return Files.createTempDirectory("corejava-runner-" + UUID.randomUUID());
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to create temp directory", ex);
        }
    }

    private void deleteQuietly(Path workDir) {
        if (workDir == null) {
            return;
        }
        try {
            if (Files.exists(workDir)) {
                Files.walk(workDir)
                        .sorted((a, b) -> b.compareTo(a))
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException ignored) {
                            }
                        });
            }
        } catch (IOException ignored) {
        }
    }

    private record ProcessResult(int exitCode, String output) {
    }
}
