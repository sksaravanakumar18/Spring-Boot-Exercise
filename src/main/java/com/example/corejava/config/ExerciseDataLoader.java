package com.example.corejava.config;

import com.example.corejava.model.Exercise;
import com.example.corejava.repository.JpaExerciseRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
public class ExerciseDataLoader implements CommandLineRunner {

    private final JpaExerciseRepository exerciseRepository;
    private final ObjectMapper objectMapper;

    public ExerciseDataLoader(JpaExerciseRepository exerciseRepository, ObjectMapper objectMapper) {
        this.exerciseRepository = exerciseRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        if (exerciseRepository.count() > 0) {
            return;
        }
        try (InputStream inputStream = new ClassPathResource("exercises.json").getInputStream()) {
            List<Exercise> exercises = objectMapper.readValue(inputStream, new TypeReference<>() {});
            exerciseRepository.saveAll(exercises.stream().map(exerciseRepository::toEntity).toList());
        }
    }
}
