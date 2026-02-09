package com.example.corejava.repository;

import com.example.corejava.entity.ExampleEntity;
import com.example.corejava.entity.ExerciseEntity;
import com.example.corejava.entity.ExerciseTestCaseEntity;
import com.example.corejava.model.Example;
import com.example.corejava.model.Exercise;
import com.example.corejava.model.ExerciseTestCase;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaExerciseRepository implements ExerciseRepository {

    private final ExerciseJpaRepository exerciseJpaRepository;

    public JpaExerciseRepository(ExerciseJpaRepository exerciseJpaRepository) {
        this.exerciseJpaRepository = exerciseJpaRepository;
    }

    @Override
    public List<Exercise> findAll() {
        return exerciseJpaRepository.findAll()
                .stream()
                .map(this::toModel)
                .toList();
    }

    @Override
    public Optional<Exercise> findById(String id) {
        return exerciseJpaRepository.findById(id)
                .map(this::toModel);
    }

    public long count() {
        return exerciseJpaRepository.count();
    }

    public void saveAll(List<ExerciseEntity> entities) {
        exerciseJpaRepository.saveAll(entities);
    }

    private Exercise toModel(ExerciseEntity entity) {
        List<Example> examples = entity.getExamples()
                .stream()
                .map(example -> new Example(example.getInputText(), example.getOutputText()))
                .toList();
        List<ExerciseTestCase> testCases = entity.getTestCases()
                .stream()
                .map(testCase -> new ExerciseTestCase(
                        testCase.getInputText(),
                        testCase.getExpectedOutput(),
                        testCase.isHidden()
                ))
                .toList();
        return new Exercise(
                entity.getId(),
                entity.getTitle(),
                entity.getTopic(),
                entity.getDifficulty(),
                entity.getStatement(),
                entity.getInputFormat(),
                entity.getOutputFormat(),
                examples,
                testCases
        );
    }

    public ExerciseEntity toEntity(Exercise exercise) {
        ExerciseEntity entity = new ExerciseEntity();
        entity.setId(exercise.id());
        entity.setTitle(exercise.title());
        entity.setTopic(exercise.topic());
        entity.setDifficulty(exercise.difficulty());
        entity.setStatement(exercise.statement());
        entity.setInputFormat(exercise.inputFormat());
        entity.setOutputFormat(exercise.outputFormat());

        List<ExampleEntity> examples = exercise.examples().stream()
                .map(example -> {
                    ExampleEntity exampleEntity = new ExampleEntity();
                    exampleEntity.setInputText(example.input());
                    exampleEntity.setOutputText(example.output());
                    exampleEntity.setExercise(entity);
                    return exampleEntity;
                })
                .toList();

        List<ExerciseTestCaseEntity> testCases = exercise.testCases().stream()
                .map(testCase -> {
                    ExerciseTestCaseEntity testCaseEntity = new ExerciseTestCaseEntity();
                    testCaseEntity.setInputText(testCase.input());
                    testCaseEntity.setExpectedOutput(testCase.expectedOutput());
                    testCaseEntity.setHidden(testCase.hidden());
                    testCaseEntity.setExercise(entity);
                    return testCaseEntity;
                })
                .toList();

        entity.setExamples(examples);
        entity.setTestCases(testCases);
        return entity;
    }
}
