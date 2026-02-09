package com.example.corejava.repository;

import com.example.corejava.model.Exercise;

public record ExerciseDefinition(Exercise exercise, ExerciseEvaluator evaluator) {
}
