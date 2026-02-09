package com.example.corejava.repository;

import com.example.corejava.model.Exercise;

import java.util.List;
import java.util.Optional;

public interface ExerciseRepository {
    List<Exercise> findAll();

    Optional<Exercise> findById(String id);
}
