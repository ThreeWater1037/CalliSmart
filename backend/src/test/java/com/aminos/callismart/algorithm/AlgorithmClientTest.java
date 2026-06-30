package com.aminos.callismart.algorithm;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlgorithmClientTest {
    @TempDir
    Path tempDir;

    @Test
    void evaluateReturnsParsedResult() throws Exception {
        Path resultImage = Files.write(tempDir.resolve("result.jpg"), new byte[]{1});
        AlgorithmClient client = client((command, workingDirectory, timeout) ->
                new ExecutionResult(0, """
                        {"word":"皑","score":0.82,"resultImage":"%s"}
                        """.formatted(escape(resultImage)), "")
        );

        AlgorithmResult result = client.evaluate(tempDir.resolve("upload.jpg"), (short) 1, tempDir);

        assertEquals("皑", result.word());
        assertEquals(0.82, result.score());
        assertEquals(resultImage.toAbsolutePath().normalize(), result.resultImage());
    }

    @Test
    void evaluateFailsWhenProcessExitsNonZero() {
        AlgorithmClient client = client((command, workingDirectory, timeout) ->
                new ExecutionResult(1, "", "sample library miss")
        );

        AlgorithmException exception = assertThrows(
                AlgorithmException.class,
                () -> client.evaluate(tempDir.resolve("upload.jpg"), (short) 1, tempDir)
        );
        assertEquals("sample library miss", exception.getMessage());
    }

    @Test
    void evaluateFailsOnTimeout() {
        AlgorithmClient client = client((command, workingDirectory, timeout) -> {
            throw new TimeoutException("slow");
        });

        AlgorithmException exception = assertThrows(
                AlgorithmException.class,
                () -> client.evaluate(tempDir.resolve("upload.jpg"), (short) 1, tempDir)
        );
        assertEquals("Algorithm process timed out", exception.getMessage());
    }

    @Test
    void evaluateFailsOnInvalidJson() {
        AlgorithmClient client = client((command, workingDirectory, timeout) ->
                new ExecutionResult(0, "not-json", "")
        );

        AlgorithmException exception = assertThrows(
                AlgorithmException.class,
                () -> client.evaluate(tempDir.resolve("upload.jpg"), (short) 1, tempDir)
        );
        assertEquals("Algorithm returned invalid JSON", exception.getMessage());
    }

    @Test
    void evaluateFailsWhenResultImageIsMissing() {
        Path missingImage = tempDir.resolve("missing.jpg");
        AlgorithmClient client = client((command, workingDirectory, timeout) ->
                new ExecutionResult(0, """
                        {"word":"皑","score":0.82,"resultImage":"%s"}
                        """.formatted(escape(missingImage)), "")
        );

        AlgorithmException exception = assertThrows(
                AlgorithmException.class,
                () -> client.evaluate(tempDir.resolve("upload.jpg"), (short) 1, tempDir)
        );
        assertEquals("Algorithm result image does not exist: " + missingImage.toAbsolutePath().normalize(), exception.getMessage());
    }

    private AlgorithmClient client(CommandExecutor executor) {
        AlgorithmProperties properties = new AlgorithmProperties();
        properties.setPython("python");
        properties.setScript(tempDir.resolve("evaluate_cli.py").toString());
        properties.setWorkDir(tempDir.resolve("work").toString());
        return new AlgorithmClient(properties, new ObjectMapper(), executor);
    }

    private String escape(Path path) {
        return path.toAbsolutePath().normalize().toString().replace("\\", "\\\\");
    }
}
