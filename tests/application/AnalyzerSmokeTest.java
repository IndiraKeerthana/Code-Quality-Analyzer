package application;

import java.util.Map;

public final class AnalyzerSmokeTest {
    public static void main(String[] args) {
        String source = "public class Example {\n"
                + "    // A simple decision\n"
                + "    public int value(int x) {\n"
                + "        if (x > 0) { return x; }\n"
                + "        return 0;\n"
                + "    }\n"
                + "}";

        CodeMetrics metrics = MetricsAnalyzer.analyze(source);
        require(metrics.toMap().size() == 29, "Expected 29 metrics");
        require(metrics.loc == 7, "Expected seven source lines");
        require(metrics.commentLines == 1, "Expected one comment line");
        require(metrics.classCount == 1, "Expected one class");
        require(metrics.methodCount == 1, "Expected one method");
        require(metrics.cyclomaticComplexity == 2, "Expected baseline plus one if");
        require(metrics.returnCount == 2, "Expected two return statements");

        CodeMetrics windows = MetricsAnalyzer.analyze(source.replace("\n", "\r\n"));
        require(windows.toMap().equals(metrics.toMap()), "CRLF and LF metrics should agree");

        CodeMetrics empty = MetricsAnalyzer.analyze("");
        require(empty.classCount == 0 && empty.methodCount == 0,
                "Empty source should not have declarations");

        checkScores(metrics);
        checkScores(empty);
        System.out.println("Analyzer smoke tests passed.");
    }

    private static void checkScores(CodeMetrics metrics) {
        Map<String, Integer> scores = ScoreCalculator.calculateScores(metrics);
        require(scores.keySet().equals(java.util.Set.of("DocumentationScore", "QualityScore", "MemoryScore")),
                "Expected three score categories");
        for (int score : scores.values()) {
            require(score >= 0 && score <= 100, "Scores should be between 0 and 100");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
