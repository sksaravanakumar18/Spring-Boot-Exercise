package com.example.corejava.controller;

import com.example.corejava.dto.ExerciseDetailResponse;
import com.example.corejava.dto.ExerciseSummaryResponse;
import com.example.corejava.dto.CodeSubmitResponse;
import com.example.corejava.dto.ProgressResponse;
import com.example.corejava.dto.RunExerciseResponse;
import com.example.corejava.dto.SubmitCodeRequest;
import com.example.corejava.dto.SubmitExerciseRequest;
import com.example.corejava.dto.SubmitExerciseResponse;
import com.example.corejava.service.ExerciseService;
import com.example.corejava.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {

    private final ExerciseService exerciseService;
    private final ProgressService progressService;

    public ExerciseController(ExerciseService exerciseService, ProgressService progressService) {
        this.exerciseService = exerciseService;
        this.progressService = progressService;
    }

    @GetMapping
    public List<ExerciseSummaryResponse> listExercises() {
        return exerciseService.listExercises();
    }

    @GetMapping("/{id}")
    public ExerciseDetailResponse getExercise(@PathVariable String id) {
        return exerciseService.getExercise(id);
    }

    @PostMapping("/{id}/run")
    public RunExerciseResponse runExercise(@PathVariable String id) {
        return exerciseService.runExercise(id);
    }

    @PostMapping("/{id}/submit")
    public SubmitExerciseResponse submitExercise(
            @PathVariable String id,
            @Valid @RequestBody SubmitExerciseRequest request,
            @RequestParam(defaultValue = "guest") String userId
    ) {
        SubmitExerciseResponse response = exerciseService.submitExercise(id, request);
        progressService.recordScore(userId, id, response.score());
        return response;
    }

    @PostMapping("/{id}/submit-code")
    public CodeSubmitResponse submitCode(
            @PathVariable String id,
            @Valid @RequestBody SubmitCodeRequest request,
            @RequestParam(defaultValue = "guest") String userId
    ) {
        CodeSubmitResponse response = exerciseService.submitCode(id, request.code());
        if (response.compiled()) {
            progressService.recordScore(userId, id, response.score());
        }
        return response;
    }

    @GetMapping("/progress/{userId}")
    public ProgressResponse getProgress(@PathVariable String userId) {
        return progressService.getProgress(userId);
    }

    @PostMapping("/progress/{userId}/reset")
    public void resetProgress(@PathVariable String userId) {
        progressService.resetProgress(userId);
    }
}
