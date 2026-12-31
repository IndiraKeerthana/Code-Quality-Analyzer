# Code Quality Analyzer

A JavaFX desktop application that analyzes a selected Java source file, calculates 29 heuristic code metrics, and displays an HTML report in a WebView.

Built as an academic Java project to explore static analysis, desktop application development and software quality measurement.

## Features

- Select a local `.java` file using the JavaFX file chooser.
- Calculate metrics with `MetricsAnalyzer` and store them in `CodeMetrics`.
- Calculate separate documentation, quality and memory scores with `ScoreCalculator`.
- Generate an HTML metrics table and percentage scores using the report template.

## Implemented metrics

The 29 metrics below correspond to the fields in [CodeMetrics.java](src/application/CodeMetrics.java) and the implementation in [MetricsAnalyzer.java](src/application/MetricsAnalyzer.java).

| Group | Metrics |
| --- | --- |
| Basic (8) | Lines, empty lines, comment lines, comment-to-code ratio, classes, interfaces, methods, average method length |
| Complexity (7) | Estimated cyclomatic complexity, nesting depth, decision statements, loops, returns, possible recursion, exception handling |
| OOP (6) | Fields, static fields, static methods, inheritance occurrences, private fields, unique import packages |
| Memory and resources (5) | Allocation indicators, String object creation, file I/O indicators, thread usage indicators, possible resource leaks |
| Style and quality (3) | Methods over 40 lines, long-class flag (over 500 lines of source), repeated five-line blocks |

### Scoring

The documentation score is based on the percentage of comment lines. Quality and memory scores start from 100 and apply capped, heuristic penalties for signals such as complexity, nesting, duplication, allocations and possible unclosed resources. See [ScoreCalculator.java](src/application/ScoreCalculator.java) for the exact formulas.

These are regex- and text-based estimates, not compiler-validated measurements. Some counts can include comments, strings or local variables; the analyzer does not measure actual runtime memory usage or prove resource leaks.

## Architecture

```mermaid
flowchart LR
  A[JavaFX file chooser] --> B[MetricsAnalyzer]
  B --> C[CodeMetrics]
  C --> D[ScoreCalculator]
  C --> E[HTMLReportGenerator]
  D --> E
  E --> F[JavaFX WebView]
```

## Project structure

```text
src/application/
├── Main.java
├── Main.fxml
├── FileChooserController.java
├── CodeMetrics.java
├── MetricsAnalyzer.java
├── ScoreCalculator.java
└── HTMLReportGenerator.java
resources/
└── template.html
tests/application/
└── AnalyzerSmokeTest.java
```

## Run locally

The checked-in Eclipse configuration targets Java 25 and JavaFX SDK 25.0.1. Install a compatible JDK and JavaFX SDK, then:

1. Clone the repository and import it as an existing Eclipse project.
2. Update the JavaFX library paths in the Eclipse build path to point to your installed SDK.
3. Open the run configuration for `application.Main`. Set the working directory to the project root so the report template can be found.
4. Add VM arguments, replacing the module path with your local JavaFX SDK location:

```text
--module-path "C:\path\to\javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml,javafx.web --enable-native-access=javafx.graphics
```

Run `Main.java`, select a Java source file, and view the resulting report.

## Core regression checks

The core analyzer and score calculator do not require the JavaFX runtime. From the repository root, use a JDK to compile and run the dependency-free smoke test:

```bash
javac -d out src/application/CodeMetrics.java src/application/MetricsAnalyzer.java src/application/ScoreCalculator.java tests/application/AnalyzerSmokeTest.java
java -cp out application.AnalyzerSmokeTest
```

These checks cover metric count, simple code analysis, line-ending consistency and score bounds. They are not a substitute for full parser accuracy or GUI testing. The core smoke test passed locally with the Java 21 compiler and in the [GitHub Actions workflow](https://github.com/IndiraKeerthana/Code-Quality-Analyzer/actions/workflows/core-tests.yml). The JavaFX GUI was not exercised. Generated Eclipse `bin/` output is ignored; Eclipse recreates it when building.

## Planned improvements

- Introduce a reproducible Maven or Gradle build that avoids machine-specific paths.
- Expand regression tests and improve analysis with a Java parser.
- Improve report visualizations and support multi-file analysis or PDF export.

## Author

Indira Keerthana Pulla — academic Java project.
