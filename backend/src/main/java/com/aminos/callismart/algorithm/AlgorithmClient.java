package com.aminos.callismart.algorithm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
public class AlgorithmClient {
    private final AlgorithmProperties properties;
    private final ObjectMapper objectMapper;
    private final CommandExecutor commandExecutor;

    @Autowired
    public AlgorithmClient(AlgorithmProperties properties, ObjectMapper objectMapper) {
        this(properties, objectMapper, new ProcessCommandExecutor());
    }

    AlgorithmClient(AlgorithmProperties properties, ObjectMapper objectMapper, CommandExecutor commandExecutor) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.commandExecutor = commandExecutor;
    }

    public Path createRequestDirectory() throws IOException {
        Path workDir = resolvePath(properties.getWorkDir());
        Files.createDirectories(workDir);
        return Files.createTempDirectory(workDir, "eval-");
    }

    public AlgorithmResult evaluate(Path imagePath, Short font, Path outputDir) {
        Path script = resolvePath(properties.getScript());
        List<String> command = List.of(
                properties.getPython(),
                script.toString(),
                "--image",
                imagePath.toAbsolutePath().normalize().toString(),
                "--font",
                String.valueOf(font),
                "--output-dir",
                outputDir.toAbsolutePath().normalize().toString()
        );

        try {
            ExecutionResult execution = commandExecutor.execute(
                    command,
                    script.getParent(),
                    Duration.ofSeconds(properties.getTimeoutSeconds())
            );
            if (execution.exitCode() != 0) {
                log.warn("Algorithm failed with exit code {}: {}", execution.exitCode(), execution.stderr());
                throw new AlgorithmException(cleanMessage(execution.stderr(), "Algorithm process failed"));
            }
            return parseResult(execution.stdout());
        } catch (TimeoutException e) {
            throw new AlgorithmException("Algorithm process timed out", e);
        } catch (IOException e) {
            throw new AlgorithmException("Could not run algorithm process", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AlgorithmException("Algorithm process was interrupted", e);
        }
    }

    AlgorithmResult parseResult(String stdout) {
        try {
            JsonNode json = objectMapper.readTree(stdout.trim());
            String word = json.path("word").asText(null);
            Double score = json.hasNonNull("score") ? json.get("score").asDouble() : null;
            String resultImage = json.path("resultImage").asText(null);
            if (word == null || word.isBlank() || score == null || resultImage == null || resultImage.isBlank()) {
                throw new AlgorithmException("Algorithm returned incomplete result");
            }

            Path resultImagePath = Paths.get(resultImage).toAbsolutePath().normalize();
            if (!Files.isRegularFile(resultImagePath)) {
                throw new AlgorithmException("Algorithm result image does not exist: " + resultImagePath);
            }
            return new AlgorithmResult(word, score, resultImagePath);
        } catch (AlgorithmException e) {
            throw e;
        } catch (Exception e) {
            throw new AlgorithmException("Algorithm returned invalid JSON", e);
        }
    }

    private Path resolvePath(String value) {
        Path path = Paths.get(value);
        if (path.isAbsolute()) {
            return path.normalize();
        }
        return Paths.get("").toAbsolutePath().resolve(path).normalize();
    }

    private String cleanMessage(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.strip();
    }
}

interface CommandExecutor {
    ExecutionResult execute(List<String> command, Path workingDirectory, Duration timeout)
            throws IOException, InterruptedException, TimeoutException;
}

record ExecutionResult(int exitCode, String stdout, String stderr) {
}

class ProcessCommandExecutor implements CommandExecutor {
    @Override
    public ExecutionResult execute(List<String> command, Path workingDirectory, Duration timeout)
            throws IOException, InterruptedException, TimeoutException {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        if (workingDirectory != null) {
            processBuilder.directory(workingDirectory.toFile());
        }
        Process process = processBuilder.start();
        CompletableFuture<String> stdout = CompletableFuture.supplyAsync(() -> readAll(process.getInputStream()));
        CompletableFuture<String> stderr = CompletableFuture.supplyAsync(() -> readAll(process.getErrorStream()));

        boolean completed = process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS);
        if (!completed) {
            process.destroyForcibly();
            throw new TimeoutException("Algorithm process timed out");
        }

        return new ExecutionResult(process.exitValue(), stdout.join(), stderr.join());
    }

    private String readAll(InputStream inputStream) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (!builder.isEmpty()) {
                    builder.append(System.lineSeparator());
                }
                builder.append(line);
            }
            return builder.toString();
        } catch (IOException e) {
            return e.getMessage();
        }
    }
}
