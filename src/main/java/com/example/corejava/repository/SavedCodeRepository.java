package com.example.corejava.repository;

import com.example.corejava.entity.SavedCodeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SavedCodeRepository extends JpaRepository<SavedCodeEntity, Long> {
    Optional<SavedCodeEntity> findByUserIdAndExerciseId(String userId, String exerciseId);
    void deleteByUserId(String userId);
}
