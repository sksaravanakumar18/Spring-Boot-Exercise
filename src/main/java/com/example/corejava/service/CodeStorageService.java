package com.example.corejava.service;

import com.example.corejava.entity.SavedCodeEntity;
import com.example.corejava.repository.SavedCodeRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CodeStorageService {

    private final SavedCodeRepository repository;

    public CodeStorageService(SavedCodeRepository repository) {
        this.repository = repository;
    }

    public void save(String userId, String exerciseId, String code) {
        SavedCodeEntity entity = repository.findByUserIdAndExerciseId(userId, exerciseId)
                .orElseGet(SavedCodeEntity::new);
        entity.setUserId(userId);
        entity.setExerciseId(exerciseId);
        entity.setCodeText(code);
        entity.setSavedAt(Instant.now());
        repository.save(entity);
    }

    public SavedCode get(String userId, String exerciseId) {
        return repository.findByUserIdAndExerciseId(userId, exerciseId)
                .map(entity -> new SavedCode(entity.getCodeText(), entity.getSavedAt()))
                .orElse(null);
    }

    public record SavedCode(String code, Instant savedAt) {
    }
}
