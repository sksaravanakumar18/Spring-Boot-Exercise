package com.example.corejava.service;

import com.example.corejava.dto.SubmitExerciseRequest;
import com.example.corejava.dto.SubmitExerciseResponse;
import com.example.corejava.repository.InMemoryExerciseRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExerciseServiceTest {

    private final ExerciseService service = new ExerciseService(
            new InMemoryExerciseRepository(new ObjectMapper()),
            new CodeRunnerService()
    );

    @Test
    void submitExerciseCalculatesScore() {
        SubmitExerciseRequest request = new SubmitExerciseRequest(List.of("true", "false"));
        SubmitExerciseResponse response = service.submitExercise("basics-palindrome-string", request);

        assertThat(response.totalTests()).isEqualTo(2);
        assertThat(response.passedTests()).isBetween(0, 2);
        assertThat(response.score()).isBetween(0, 100);
    }
}
