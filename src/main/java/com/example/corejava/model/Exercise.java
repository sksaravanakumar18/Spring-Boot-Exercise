package com.example.corejava.model;

import java.util.List;

public record Exercise(
        String id,
        String title,
        String topic,
        String difficulty,
        String statement,
        String inputFormat,
        String outputFormat,
        List<Example> examples,
        List<ExerciseTestCase> testCases
) {
}
