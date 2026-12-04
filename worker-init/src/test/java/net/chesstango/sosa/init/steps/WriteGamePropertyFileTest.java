package net.chesstango.sosa.init.steps;

import net.chesstango.sosa.messages.worker.GameStart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Mauricio Coria
 */
class WriteGamePropertyFileTest {

    @TempDir
    Path tempDir;

    private WriteGamePropertyFile writeGamePropertyFile;

    @BeforeEach
    void setUp() {
        writeGamePropertyFile = new WriteGamePropertyFile(tempDir.toString());
    }

    @Test
    @DisplayName("Constructor throws IllegalArgumentException if directory does not exist")
    void constructorDirectoryDoesNotExist() {
        Path nonExistent = tempDir.resolve("non_existent_dir");
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new WriteGamePropertyFile(nonExistent.toString())
        );
        assertTrue(exception.getMessage().contains("Directory does not exist"));
    }

    @Test
    @DisplayName("Constructor throws IllegalArgumentException if path is not a directory")
    void constructorPathIsNotDirectory() throws IOException {
        Path regularFile = tempDir.resolve("some_file.txt");
        Files.createFile(regularFile);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new WriteGamePropertyFile(regularFile.toString())
        );
        assertTrue(exception.getMessage().contains("Path is not a directory"));
    }

    @Test
    @DisplayName("writePropertyFile creates game.properties file with expected values")
    void writePropertyFileSuccess() throws IOException {
        writeGamePropertyFile.writePropertyFile("game-12345", "black");

        Path propertyFile = tempDir.resolve("game.properties");
        assertTrue(Files.exists(propertyFile));

        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(propertyFile)) {
            props.load(in);
        }

        assertEquals("game-12345", props.getProperty("gameId"));
        assertEquals("black", props.getProperty("color"));

        StepExecution stepExecution = mock(StepExecution.class);
        assertEquals(ExitStatus.COMPLETED, writeGamePropertyFile.afterStep(stepExecution));
    }

    @Test
    @DisplayName("Full step execution with GameStart in ExecutionContext")
    void fullStepExecution() throws Exception {
        GameStart gameStart = new GameStart("game-abc", "white");

        StepExecution stepExecution = mock(StepExecution.class);
        JobExecution jobExecution = mock(JobExecution.class);
        ExecutionContext executionContext = new ExecutionContext();
        executionContext.put("gameStart", gameStart);

        when(stepExecution.getJobExecution()).thenReturn(jobExecution);
        when(jobExecution.getExecutionContext()).thenReturn(executionContext);

        writeGamePropertyFile.beforeStep(stepExecution);

        StepContribution stepContribution = mock(StepContribution.class);
        ChunkContext chunkContext = mock(ChunkContext.class);

        RepeatStatus status = writeGamePropertyFile.execute(stepContribution, chunkContext);
        assertEquals(RepeatStatus.FINISHED, status);

        Path propertyFile = tempDir.resolve("game.properties");
        assertTrue(Files.exists(propertyFile));

        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(propertyFile)) {
            props.load(in);
        }

        assertEquals("game-abc", props.getProperty("gameId"));
        assertEquals("white", props.getProperty("color"));
        assertEquals(ExitStatus.COMPLETED, writeGamePropertyFile.afterStep(stepExecution));
    }

    @Test
    @DisplayName("writePropertyFile handles IOException gracefully and sets status to FAILED")
    void writePropertyFileFailure() throws IOException {
        Path propertyFileAsDir = tempDir.resolve("game.properties");
        Files.createDirectory(propertyFileAsDir);

        writeGamePropertyFile.writePropertyFile("game-error", "white");

        StepExecution stepExecution = mock(StepExecution.class);
        assertEquals(ExitStatus.FAILED, writeGamePropertyFile.afterStep(stepExecution));
    }
}
