package com.example.corejava.controller;

import com.example.corejava.dto.SubmitExerciseRequest;
import com.example.corejava.dto.SubmitExerciseResponse;
import com.example.corejava.exception.NotFoundException;
import com.example.corejava.model.Exercise;
import com.example.corejava.model.ExerciseTestCase;
import com.example.corejava.repository.ExerciseRepository;
import com.example.corejava.service.ExerciseService;
import com.example.corejava.service.ProgressService;
import com.example.corejava.service.CodeStorageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.List;

@Controller
public class ExercisePageController {

    private final ExerciseService exerciseService;
    private final ExerciseRepository repository;
    private final ProgressService progressService;
    private final CodeStorageService codeStorageService;

    public ExercisePageController(
            ExerciseService exerciseService,
            ExerciseRepository repository,
            ProgressService progressService,
            CodeStorageService codeStorageService
    ) {
        this.exerciseService = exerciseService;
        this.repository = repository;
        this.progressService = progressService;
        this.codeStorageService = codeStorageService;
    }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "guest") String userId, Model model) {
        model.addAttribute("userId", userId);
        model.addAttribute("groupedExercises", exerciseService.listExercisesByTopic());
        model.addAttribute("progress", progressService.getProgress(userId));
        return "index";
    }

    @GetMapping("/exercises/{id}")
    public String exerciseDetail(
            @PathVariable String id,
            @RequestParam(defaultValue = "guest") String userId,
            Model model
    ) {
        Exercise exercise = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Exercise not found"));
        model.addAttribute("userId", userId);
        model.addAttribute("exercise", exercise);
        model.addAttribute("publicTests", exercise.testCases().stream().filter(test -> !test.hidden()).toList());
        model.addAttribute("hiddenCount", exercise.testCases().stream().filter(ExerciseTestCase::hidden).count());
        model.addAttribute("progress", progressService.getProgress(userId));
        model.addAttribute("suggestion", exerciseService.suggestApproach(exercise));
        model.addAttribute("suggestedCode", exerciseService.suggestCode(exercise));
        var saved = codeStorageService.get(userId, id);
        if (saved != null) {
            model.addAttribute("codeValue", saved.code());
            model.addAttribute("codeSavedAt", saved.savedAt());
        }
        return "exercise";
    }

    @PostMapping("/exercises/{id}/run")
    public String runExercise(
            @PathVariable String id,
            @RequestParam(defaultValue = "guest") String userId,
            Model model
    ) {
        Exercise exercise = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Exercise not found"));
        model.addAttribute("userId", userId);
        model.addAttribute("exercise", exercise);
        model.addAttribute("publicTests", exercise.testCases().stream().filter(test -> !test.hidden()).toList());
        model.addAttribute("hiddenCount", exercise.testCases().stream().filter(ExerciseTestCase::hidden).count());
        model.addAttribute("runOutputs", exerciseService.runExercise(id).outputs());
        return "exercise";
    }

    @PostMapping("/exercises/{id}/submit")
    public String submitExercise(
            @PathVariable String id,
            @RequestParam(defaultValue = "guest") String userId,
            @RequestParam(required = false) String outputsText,
            Model model
    ) {
        List<String> outputs = parseOutputs(outputsText);
        SubmitExerciseResponse response = exerciseService.submitExercise(id, new SubmitExerciseRequest(outputs));
        progressService.recordScore(userId, id, response.score());

        Exercise exercise = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Exercise not found"));
        model.addAttribute("userId", userId);
        model.addAttribute("exercise", exercise);
        model.addAttribute("publicTests", exercise.testCases().stream().filter(test -> !test.hidden()).toList());
        model.addAttribute("hiddenCount", exercise.testCases().stream().filter(ExerciseTestCase::hidden).count());
        model.addAttribute("submitResult", response);
        model.addAttribute("progress", progressService.getProgress(userId));
        return "exercise";
    }

    @PostMapping("/exercises/{id}/submit-code")
    public String submitCode(
            @PathVariable String id,
            @RequestParam(defaultValue = "guest") String userId,
            @RequestParam String code,
            Model model
    ) {
        codeStorageService.save(userId, id, code);
        var response = exerciseService.submitCode(id, code);
        if (response.compiled()) {
            progressService.recordScore(userId, id, response.score());
        }

        Exercise exercise = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Exercise not found"));
        model.addAttribute("userId", userId);
        model.addAttribute("exercise", exercise);
        model.addAttribute("publicTests", exercise.testCases().stream().filter(test -> !test.hidden()).toList());
        model.addAttribute("hiddenCount", exercise.testCases().stream().filter(ExerciseTestCase::hidden).count());
        model.addAttribute("codeResult", response);
        model.addAttribute("progress", progressService.getProgress(userId));
        model.addAttribute("codeValue", code);
        model.addAttribute("codeSavedAt", codeStorageService.get(userId, id).savedAt());
        model.addAttribute("suggestion", exerciseService.suggestApproach(exercise));
        model.addAttribute("suggestedCode", exerciseService.suggestCode(exercise));
        return "exercise";
    }

    @PostMapping("/exercises/{id}/save-code")
    public String saveCode(
            @PathVariable String id,
            @RequestParam(defaultValue = "guest") String userId,
            @RequestParam String code
    ) {
        codeStorageService.save(userId, id, code);
        return "redirect:/exercises/" + id + "?userId=" + userId;
    }

    @GetMapping("/progress")
    public String progress(@RequestParam(defaultValue = "guest") String userId, Model model) {
        model.addAttribute("progress", progressService.getProgress(userId));
        return "progress";
    }

    @PostMapping("/progress/reset")
    public String resetProgress(@RequestParam(defaultValue = "guest") String userId) {
        progressService.resetProgress(userId);
        return "redirect:/progress?userId=" + userId;
    }

    private List<String> parseOutputs(String outputsText) {
        if (outputsText == null || outputsText.isBlank()) {
            return List.of();
        }
        return Arrays.stream(outputsText.split("\\R"))
                .map(String::trim)
                .toList();
    }
}
