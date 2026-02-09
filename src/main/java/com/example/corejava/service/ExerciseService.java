package com.example.corejava.service;

import com.example.corejava.dto.ExerciseDetailResponse;
import com.example.corejava.dto.ExerciseSummaryResponse;
import com.example.corejava.dto.RunExerciseResponse;
import com.example.corejava.dto.CodeSubmitResponse;
import com.example.corejava.dto.SubmitExerciseRequest;
import com.example.corejava.dto.SubmitExerciseResponse;
import com.example.corejava.dto.TestCaseResult;
import com.example.corejava.exception.NotFoundException;
import com.example.corejava.model.ExerciseTestCase;
import com.example.corejava.repository.ExerciseRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ExerciseService {

    private final ExerciseRepository repository;
    private final CodeRunnerService codeRunnerService;

    public ExerciseService(ExerciseRepository repository, CodeRunnerService codeRunnerService) {
        this.repository = repository;
        this.codeRunnerService = codeRunnerService;
    }

    public List<ExerciseSummaryResponse> listExercises() {
        return repository.findAll()
                .stream()
                .map(exercise -> new ExerciseSummaryResponse(
                        exercise.id(),
                        exercise.title(),
                        exercise.topic(),
                        exercise.difficulty()
                ))
                .toList();
    }

            public Map<String, List<ExerciseSummaryResponse>> listExercisesByTopic() {
                Map<String, Integer> order = preferredTopicOrder();
            return repository.findAll()
                .stream()
                .map(exercise -> new ExerciseSummaryResponse(
                    exercise.id(),
                    exercise.title(),
                    exercise.topic(),
                    exercise.difficulty()
                ))
                        .sorted(Comparator
                                .comparing((ExerciseSummaryResponse item) -> order.getOrDefault(item.topic(), 999))
                                .thenComparing(ExerciseSummaryResponse::title))
                .collect(Collectors.groupingBy(
                    ExerciseSummaryResponse::topic,
                    LinkedHashMap::new,
                    Collectors.toList()
                ));
            }

            public String suggestApproach(com.example.corejava.model.Exercise exercise) {
                String topic = exercise.topic().toLowerCase();
                String title = exercise.title().toLowerCase();

                if (topic.contains("arrays")) {
                    return "Use index-based traversal; handle bounds and edge cases carefully.";
                }
                if (topic.contains("strings")) {
                    return "Use two pointers or frequency map; avoid extra passes when possible.";
                }
                if (topic.contains("oop")) {
                    return "Model with classes and encapsulation; keep methods small and focused.";
                }
                if (topic.contains("exception")) {
                    return "Validate inputs early and throw meaningful exceptions; use try-with-resources.";
                }
                if (topic.contains("collections")) {
                    return "Choose the right collection type; watch for ordering and duplicates.";
                }
                if (topic.contains("generics")) {
                    return "Apply bounds where needed; follow PECS for producer/consumer types.";
                }
                if (topic.contains("java 8")) {
                    return "Use streams for transformation; prefer method references when clear.";
                }
                if (topic.contains("multithreading")) {
                    return "Keep shared state minimal; use thread-safe constructs or synchronization.";
                }
                if (topic.contains("jvm")) {
                    return "Explain behavior conceptually; show small, focused examples.";
                }
                if (topic.contains("i/o")) {
                    return "Prefer buffered I/O and handle resources safely.";
                }
                if (topic.contains("serialization")) {
                    return "Be explicit about what gets serialized; test shallow vs deep copies.";
                }
                if (topic.contains("design patterns")) {
                    return "Identify roles (creator/strategy/observer) and wire them cleanly.";
                }
                if (topic.contains("reflection")) {
                    return "Use reflection sparingly; validate method/annotation existence.";
                }
                if (topic.contains("date")) {
                    return "Use java.time APIs; avoid legacy Date/Calendar.";
                }
                if (topic.contains("networking")) {
                    return "Handle timeouts and close connections properly.";
                }
                if (topic.contains("testing")) {
                    return "Write focused tests with clear assertions and arrange-act-assert.";
                }
                if (topic.contains("complexity")) {
                    return "Derive time/space complexity by counting dominant operations.";
                }
                if (topic.contains("recursion")) {
                    return "Define base case first; ensure each call reduces the problem size.";
                }
                if (topic.contains("search")) {
                    return "Use binary search on sorted input; otherwise linear scan.";
                }
                if (topic.contains("sorting")) {
                    return "Pick the sort based on constraints; watch stability and space.";
                }
                if (topic.contains("linked list")) {
                    return "Use fast/slow pointers for middle/cycle problems.";
                }
                if (topic.contains("stack") || topic.contains("queue")) {
                    return "Leverage stack/queue properties; track indices for windows.";
                }
                if (topic.contains("hash")) {
                    return "Use a HashMap/HashSet for $O(1)$ average lookups.";
                }
                if (topic.contains("two pointers")) {
                    return "Maintain left/right pointers and adjust based on condition.";
                }
                if (topic.contains("trees")) {
                    return "Use recursion for traversals; iterative with stacks/queues if needed.";
                }
                if (topic.contains("heaps")) {
                    return "Use a priority queue for top-K or streaming median problems.";
                }
                if (topic.contains("graphs")) {
                    return "Choose BFS/DFS; use visited set to avoid cycles.";
                }
                if (topic.contains("greedy")) {
                    return "Sort by the right key; prove local choice leads to global optimum.";
                }
                if (topic.contains("backtracking")) {
                    return "Use recursion with choice, explore, un-choose pattern.";
                }
                if (topic.contains("bit")) {
                    return "Use XOR and bit masks; watch for overflow with shifts.";
                }
                if (topic.contains("dynamic")) {
                    return "Define state + transition; use memoization or tabulation.";
                }
                if (topic.contains("advanced structures")) {
                    return "Define node/parent arrays; compress paths where possible.";
                }
                if (topic.contains("mini projects")) {
                    return "Start with data model and commands; keep operations consistent.";
                }

                if (title.contains("pyramid")) {
                    return "Use nested loops: spaces then stars for each row.";
                }
                if (title.contains("palindrome")) {
                    return "Compare characters from both ends or reverse and compare.";
                }
                if (title.contains("fibonacci")) {
                    return "Iterate with two variables to build the sequence.";
                }

                return "Break the problem into steps, handle edge cases, then optimize.";
            }

            public String suggestCode(com.example.corejava.model.Exercise exercise) {
                String id = exercise.id();
                if (id.equals("basics-star-pyramid")) {
                    return "import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        for (int i = 1; i <= n; i++) {\n            for (int s = 0; s < n - i; s++) System.out.print(\" \" );\n            for (int j = 0; j < 2 * i - 1; j++) System.out.print(\"*\");\n            if (i < n) System.out.println();\n        }\n        sc.close();\n    }\n}";
                }
                if (id.equals("basics-palindrome-string")) {
                    return "import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s = sc.nextLine().trim().toLowerCase();\n        int i = 0, j = s.length() - 1;\n        boolean ok = true;\n        while (i < j) {\n            if (s.charAt(i) != s.charAt(j)) { ok = false; break; }\n            i++; j--;\n        }\n        System.out.print(ok);\n        sc.close();\n    }\n}";
                }
                if (id.equals("basics-fibonacci")) {
                    return "import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        long a = 0, b = 1;\n        for (int i = 0; i < n; i++) {\n            System.out.print(a);\n            if (i < n - 1) System.out.print(\" \" );\n            long next = a + b;\n            a = b;\n            b = next;\n        }\n        sc.close();\n    }\n}";
                }
                if (id.equals("arrays-second-largest")) {
                    return "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        Integer max = null, second = null;\n        for (int i = 0; i < n; i++) {\n            int v = sc.nextInt();\n            if (max == null || v > max) { second = max; max = v; }\n            else if (v != max && (second == null || v > second)) { second = v; }\n        }\n        System.out.print(second == null ? \"NA\" : second);\n        sc.close();\n    }\n}";
                }
                if (id.equals("strings-anagram")) {
                    return "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String a = sc.nextLine().trim().toLowerCase();\n        String b = sc.nextLine().trim().toLowerCase();\n        if (a.length() != b.length()) {\n            System.out.print(false);\n            return;\n        }\n        int[] count = new int[26];\n        for (int i = 0; i < a.length(); i++) {\n            count[a.charAt(i) - 'a']++;\n            count[b.charAt(i) - 'a']--;\n        }\n        for (int c : count) {\n            if (c != 0) { System.out.print(false); return; }\n        }\n        System.out.print(true);\n    }\n}";
                }

                return "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // Read input here\n        // Solve and print output\n        sc.close();\n    }\n}";
            }

            private Map<String, Integer> preferredTopicOrder() {
                List<String> order = List.of(
                        "Basics & Syntax",
                        "Control Flow & Logic",
                        "Arrays",
                        "Strings",
                        "OOP",
                        "Exception Handling",
                        "Collections",
                        "Generics",
                        "Java 8+",
                        "Multithreading",
                        "JVM & Memory",
                        "I/O & NIO",
                        "Serialization",
                        "Design Patterns",
                        "Reflection & Annotations",
                        "Date/Time API",
                        "Networking",
                        "Testing",
                        "Complexity",
                        "Recursion",
                        "Searching",
                        "Sorting",
                        "Linked List",
                        "Stack & Queue",
                        "Hashing",
                        "Two Pointers",
                        "Trees",
                        "Heaps",
                        "Graphs",
                        "Greedy",
                        "Backtracking",
                        "Bit Manipulation",
                        "Dynamic Programming",
                        "Advanced Structures",
                        "Mini Projects"
                );
                Map<String, Integer> map = new LinkedHashMap<>();
                for (int i = 0; i < order.size(); i++) {
                    map.put(order.get(i), i);
                }
                return map;
            }

    public ExerciseDetailResponse getExercise(String id) {
        var definition = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Exercise not found"));
        return new ExerciseDetailResponse(
            definition.id(),
            definition.title(),
            definition.topic(),
            definition.difficulty(),
            definition.statement(),
            definition.inputFormat(),
            definition.outputFormat(),
            definition.examples()
        );
    }

    public RunExerciseResponse runExercise(String id) {
        var definition = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Exercise not found"));
        List<String> outputs = definition.testCases()
                .stream()
                .filter(testCase -> !testCase.hidden())
            .map(testCase -> testCase.expectedOutput())
                .toList();
        return new RunExerciseResponse(id, outputs);
    }

    public SubmitExerciseResponse submitExercise(String id, SubmitExerciseRequest request) {
        var definition = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Exercise not found"));
        List<ExerciseTestCase> tests = definition.testCases();
        List<String> outputs = request.outputs();

        int passed = 0;
        List<TestCaseResult> results = new ArrayList<>();
        for (int i = 0; i < tests.size(); i++) {
            ExerciseTestCase testCase = tests.get(i);
            String expected = testCase.expectedOutput();
            String actual = i < outputs.size() ? outputs.get(i) : "";
            boolean ok = expected.equals(actual);
            if (ok) {
                passed++;
            }
            results.add(new TestCaseResult(
                    testCase.input(),
                    expected,
                    actual,
                    ok,
                    testCase.hidden()
            ));
        }

        int score = tests.isEmpty() ? 0 : (int) Math.round((passed * 100.0) / tests.size());
        return new SubmitExerciseResponse(id, tests.size(), passed, score, results);
    }

    public CodeSubmitResponse submitCode(String id, String code) {
        var exercise = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Exercise not found"));
        return codeRunnerService.runCode(exercise, code);
    }
}
