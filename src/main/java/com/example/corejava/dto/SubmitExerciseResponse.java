package com.example.corejava.dto;

import java.util.List;

public record SubmitExerciseResponse(
        String id,
        int totalTests,
        int passedTests,
        int score,
        List<TestCaseResult> results
) {
}
