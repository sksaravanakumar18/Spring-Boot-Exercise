package com.example.corejava.repository;

import com.example.corejava.entity.ProgressEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgressRepository extends JpaRepository<ProgressEntity, Long> {
    List<ProgressEntity> findByUserId(String userId);
    Optional<ProgressEntity> findByUserIdAndExerciseId(String userId, String exerciseId);
    void deleteByUserId(String userId);
}
