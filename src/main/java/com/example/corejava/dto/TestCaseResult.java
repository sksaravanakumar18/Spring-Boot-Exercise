package com.example.corejava.dto;

public record TestCaseResult(
        String input,
        String expectedOutput,
        String actualOutput,
        boolean passed,
        boolean hidden
) {
}
