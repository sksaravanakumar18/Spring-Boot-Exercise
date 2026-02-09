package com.example.corejava.service;

import com.example.corejava.dto.ProgressEntry;
import com.example.corejava.dto.ProgressResponse;
import com.example.corejava.entity.ProgressEntity;
import com.example.corejava.repository.ExerciseRepository;
import com.example.corejava.repository.ProgressRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProgressService {

    private final ExerciseRepository repository;
    private final ProgressRepository progressRepository;

    public ProgressService(ExerciseRepository repository, ProgressRepository progressRepository) {
        this.repository = repository;
        this.progressRepository = progressRepository;
    }

    public void recordScore(String userId, String exerciseId, int score) {
        ProgressEntity entity = progressRepository
                .findByUserIdAndExerciseId(userId, exerciseId)
                .orElseGet(ProgressEntity::new);
        entity.setUserId(userId);
        entity.setExerciseId(exerciseId);
        entity.setScore(score);
        entity.setUpdatedAt(java.time.Instant.now());
        progressRepository.save(entity);
    }

    public ProgressResponse getProgress(String userId) {
        var userProgress = progressRepository.findByUserId(userId)
                .stream()
                .collect(Collectors.toMap(ProgressEntity::getExerciseId, ProgressEntity::getScore));
        List<ProgressEntry> entries = repository.findAll()
                .stream()
                .map(exercise -> new ProgressEntry(
                        exercise.id(),
                        exercise.title(),
                        userProgress.getOrDefault(exercise.id(), 0)
                ))
                .sorted(Comparator.comparing(ProgressEntry::exerciseId))
                .toList();

        int completed = (int) entries.stream().filter(entry -> entry.score() > 0).count();
        double averageScore = entries.isEmpty()
                ? 0
                : entries.stream().collect(Collectors.averagingInt(ProgressEntry::score));

        return new ProgressResponse(userId, entries.size(), completed, averageScore, entries);
    }

    public void resetProgress(String userId) {
        progressRepository.deleteByUserId(userId);
    }
}
