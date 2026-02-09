# Core Java Practice Runner

Modern Spring Boot 3.x (Java 21) app that serves predefined Core Java exercises and validates submissions against expected outputs.

## Requirements

- Java 21
- Maven
- MySQL 8+

## Run

```powershell
mvn spring-boot:run
```

## MySQL Setup

Create database:

```sql
CREATE DATABASE corejava_practice;
```

Update credentials in `src/main/resources/application.yml` if needed:

```yaml
spring:
	datasource:
		url: jdbc:mysql://localhost:3306/corejava_practice?useSSL=false&serverTimezone=UTC
		username: root
		password: root
```

## API

- `GET /api/exercises`
- `GET /api/exercises/{id}`
- `POST /api/exercises/{id}/run`
- `POST /api/exercises/{id}/submit`
- `POST /api/exercises/{id}/submit-code`
- `GET /api/exercises/progress/{userId}`
- `POST /api/exercises/progress/{userId}/reset`

## UI

- `GET /` (list exercises)
- `GET /exercises/{id}` (exercise page)
- `GET /progress` (progress page)
- `POST /progress/reset` (reset progress)

## User Flow

- Browse exercises on `/`
- Open an exercise to read the statement, examples, and submit code
- Compile & Run to score against test cases
- Check progress on `/progress`, with reset support

## Data Storage

- Exercises are loaded from `src/main/resources/exercises.json`
- Exercises are stored in MySQL using JPA (seeded on first run)
- Saved code and progress are stored in MySQL using JPA

## How the App Works

**High-level flow**

1. The UI calls Spring MVC controllers for pages and API endpoints.
2. Exercises are loaded from `exercises.json` into the repository at startup.
3. When you submit code, the runner compiles and executes it per test case.
4. Outputs are compared to expected results to compute score.
5. Progress and saved code are stored in memory keyed by `userId`.

**Core components**

- `ExercisePageController`: Renders UI pages and handles form submissions.
- `ExerciseController`: REST API for exercises, submission, and progress.
- `ExerciseService`: Orchestrates exercise retrieval and scoring.
- `CodeRunnerService`: Compiles/runs `Main.java` with timeout and captures output.
- `ProgressService`: Tracks scores per user.
- `CodeStorageService`: Stores saved code per user/exercise.

## Architecture & Complete Flow

```
Browser/UI
	|
	|  GET /, /exercises/{id}, /progress
	v
ExercisePageController  <--------------------------------------+
	|                                                           |
	|  Submit code (POST /exercises/{id}/submit-code)            |
	v                                                           |
ExerciseService -----> CodeRunnerService -----> javac/java      |
	|                        |                                  |
	|                        +--> compare with expected output   |
	|                                                           |
	+--> ProgressService (score)                                |
	+--> CodeStorageService (save)                              |
	|
	v
UI renders score/results + progress

API Clients
	|
	|  REST calls (GET/POST /api/exercises/...)
	v
ExerciseController -----> ExerciseService / ProgressService / CodeStorageService

Data Sources
	- exercises.json (static catalog loaded at startup)
	- In-memory maps for progress and saved code
```

**Complete request flow (code submission)**

1. User opens exercise page and pastes Java code.
2. UI POSTs to `/exercises/{id}/submit-code`.
3. `ExercisePageController` saves code to `CodeStorageService`.
4. `ExerciseService` calls `CodeRunnerService`.
5. `CodeRunnerService` writes `Main.java`, runs `javac`, then `java` per test.
6. Output is normalized and compared with expected output.
7. Score is computed and stored in `ProgressService`.
8. UI renders score, result table, and updated progress.

**Controller → Service → Repository (JPA-ready flow)**

1. **Controller** receives HTTP request and validates input.
2. **Service** contains business logic (compile/run, scoring, progress updates).
3. **Repository** provides data access (currently in-memory or JSON; can be swapped with JPA).

**JPA upgrade path (if you add a database)**

- Replace in-memory services with Spring Data JPA repositories.
- Persist `Exercise`, `SavedCode`, and `Progress` entities in a DB.
- Controllers and services stay the same; only repository implementations change.

## Code Highlighting

The editor uses Highlight.js from a CDN for Java syntax highlighting.

### Example

Run public tests:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/exercises/palindrome-string/run
```

Submit outputs:

```powershell
$body = @{ outputs = @('true','true','false') } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/exercises/palindrome-string/submit?userId=guest -Body $body -ContentType 'application/json'
```

Submit Java code:

```powershell
$code = @'
public class Main {
	public static void main(String[] args) throws Exception {
		java.util.Scanner scanner = new java.util.Scanner(System.in);
		int n = scanner.nextInt();
		StringBuilder builder = new StringBuilder();
		for (int i = 1; i <= n; i++) {
			builder.append(i);
		}
		System.out.print(builder.toString());
	}
}
'@
$body = @{ code = $code } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/exercises/basics-fibonacci/submit-code?userId=guest -Body $body -ContentType 'application/json'
```
