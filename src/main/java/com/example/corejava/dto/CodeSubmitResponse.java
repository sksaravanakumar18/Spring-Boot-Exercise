package com.example.corejava.dto;

import java.util.List;

public record CodeSubmitResponse(
        String id,
        boolean compiled,
        String compileOutput,
        int totalTests,
        int passedTests,
        int score,
        List<TestCaseResult> results
) {
}
