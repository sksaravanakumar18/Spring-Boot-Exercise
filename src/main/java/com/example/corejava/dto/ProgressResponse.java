package com.example.corejava.dto;

import java.util.List;

public record ProgressResponse(
        String userId,
        int totalExercises,
        int completedExercises,
        double averageScore,
        List<ProgressEntry> entries
) {
}
