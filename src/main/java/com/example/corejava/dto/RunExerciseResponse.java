package com.example.corejava.dto;

import java.util.List;

public record RunExerciseResponse(
        String id,
        List<String> outputs
) {
}
