package com.example.corejava.repository;

import com.example.corejava.model.Exercise;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

public class InMemoryExerciseRepository implements ExerciseRepository {

    private final List<Exercise> exercises;

    public InMemoryExerciseRepository(ObjectMapper objectMapper) {
        this.exercises = loadExercises(objectMapper);
    }

    @Override
    public List<Exercise> findAll() {
        return exercises;
    }

    @Override
    public Optional<Exercise> findById(String id) {
        return exercises.stream()
                .filter(exercise -> exercise.id().equals(id))
                .findFirst();
    }

    private List<Exercise> loadExercises(ObjectMapper objectMapper) {
        try (InputStream inputStream = new ClassPathResource("exercises.json").getInputStream()) {
            return objectMapper.readValue(inputStream, new TypeReference<>() {
            });
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load exercises catalog", ex);
        }
    }
}
