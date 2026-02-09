package com.example.corejava.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SubmitExerciseRequest(
        @NotEmpty List<String> outputs
) {
}
