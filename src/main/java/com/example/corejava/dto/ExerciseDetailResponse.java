package com.example.corejava.dto;

import com.example.corejava.model.Example;

import java.util.List;

public record ExerciseDetailResponse(
        String id,
        String title,
        String topic,
        String difficulty,
        String statement,
        String inputFormat,
        String outputFormat,
        List<Example> examples
) {
}
