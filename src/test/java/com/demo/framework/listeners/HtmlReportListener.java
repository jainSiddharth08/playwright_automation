package com.demo.framework.listeners;

import com.demo.framework.constants.FrameworkConstants;
import com.demo.framework.utils.ArtifactUtils;
import com.demo.framework.utils.ConfigLoader;
import org.testng.IReporter;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.xml.XmlSuite;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class HtmlReportListener implements IReporter {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss").withZone(ZoneId.systemDefault());

    @Override
    public void generateReport(List<XmlSuite> xmlSuites, List<ISuite> suites, String outputDirectory) {
        ArtifactUtils.ensureArtifactDirectoriesExist();

        List<ReportEntry> entries = collectEntries(suites);
        ReportSummary summary = ReportSummary.from(entries);
        Path reportPath = FrameworkConstants.TESTNG_REPORT_DIR.resolve("index.html");

        try {
            Files.createDirectories(reportPath.getParent());
            Files.writeString(reportPath, buildHtml(summary, entries, suites), StandardCharsets.UTF_8);
            System.out.println("Custom TestNG HTML report generated at: " + reportPath.toAbsolutePath());
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to write TestNG HTML report", exception);
        }
    }

    private List<ReportEntry> collectEntries(List<ISuite> suites) {
        List<ReportEntry> entries = new ArrayList<>();
        for (ISuite suite : suites) {
            for (ISuiteResult suiteResult : suite.getResults().values()) {
                ITestContext context = suiteResult.getTestContext();
                addEntries(entries, suite.getName(), context.getPassedTests().getAllResults(), "PASSED");
                addEntries(entries, suite.getName(), context.getFailedTests().getAllResults(), "FAILED");
                addEntries(entries, suite.getName(), context.getSkippedTests().getAllResults(), "SKIPPED");
            }
        }

        return entries.stream()
                .sorted(Comparator.comparingLong(ReportEntry::startMillis))
                .toList();
    }

    private void addEntries(List<ReportEntry> entries, String suiteName, Set<ITestResult> results, String status) {
        results.forEach(result -> entries.add(ReportEntry.from(suiteName, status, result)));
    }

    private String buildHtml(ReportSummary summary, List<ReportEntry> entries, List<ISuite> suites) {
        String suiteNames = suites.stream()
                .map(ISuite::getName)
                .collect(Collectors.joining(", "));

        String summaryCards = """
                <section class="summary-grid">
                  <article class="summary-card total">
                    <span class="label">Total</span>
                    <strong>%d</strong>
                  </article>
                  <article class="summary-card passed">
                    <span class="label">Passed</span>
                    <strong>%d</strong>
                  </article>
                  <article class="summary-card failed">
                    <span class="label">Failed</span>
                    <strong>%d</strong>
                  </article>
                  <article class="summary-card skipped">
                    <span class="label">Skipped</span>
                    <strong>%d</strong>
                  </article>
                  <article class="summary-card neutral">
                    <span class="label">Pass Rate</span>
                    <strong>%s</strong>
                  </article>
                  <article class="summary-card neutral">
                    <span class="label">Duration</span>
                    <strong>%s</strong>
                  </article>
                </section>
                """.formatted(
                summary.total(),
                summary.passed(),
                summary.failed(),
                summary.skipped(),
                summary.passRate(),
                summary.durationText()
        );

        String executionMeta = """
                <section class="meta-grid">
                  <div class="meta-card">
                    <span>Suites</span>
                    <strong>%s</strong>
                  </div>
                  <div class="meta-card">
                    <span>Browser</span>
                    <strong>%s</strong>
                  </div>
                  <div class="meta-card">
                    <span>Headless</span>
                    <strong>%s</strong>
                  </div>
                  <div class="meta-card">
                    <span>Base URL</span>
                    <strong>%s</strong>
                  </div>
                  <div class="meta-card">
                    <span>Generated</span>
                    <strong>%s</strong>
                  </div>
                </section>
                """.formatted(
                escapeHtml(suiteNames),
                escapeHtml(ConfigLoader.get("browser")),
                escapeHtml(ConfigLoader.get("headless")),
                escapeHtml(ConfigLoader.get("baseUrl")),
                escapeHtml(DATE_TIME_FORMAT.format(Instant.now()))
        );

        String resultRows = entries.stream()
                .map(this::buildResultCard)
                .collect(Collectors.joining(System.lineSeparator()));

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <title>TestNG Execution Report</title>
                  <style>
                    :root {
                      --bg: #f4efe7;
                      --panel: #fffdf9;
                      --border: #d9cdbd;
                      --text: #1f2933;
                      --muted: #6b7280;
                      --passed: #1f7a4d;
                      --failed: #b42318;
                      --skipped: #946200;
                      --neutral: #305f72;
                      --shadow: 0 18px 48px rgba(44, 62, 80, 0.10);
                    }
                    * { box-sizing: border-box; }
                    body {
                      margin: 0;
                      font-family: "Segoe UI", "Trebuchet MS", sans-serif;
                      color: var(--text);
                      background:
                        radial-gradient(circle at top left, rgba(228, 196, 145, 0.35), transparent 30%%),
                        radial-gradient(circle at top right, rgba(71, 123, 142, 0.18), transparent 28%%),
                        linear-gradient(180deg, #f8f3ec 0%%, var(--bg) 100%%);
                    }
                    .container {
                      width: min(1200px, calc(100%% - 32px));
                      margin: 0 auto;
                      padding: 32px 0 48px;
                    }
                    .hero {
                      background: linear-gradient(135deg, #234e52 0%%, #305f72 58%%, #e2a33a 100%%);
                      color: #f9fafb;
                      border-radius: 24px;
                      padding: 28px;
                      box-shadow: var(--shadow);
                    }
                    .hero h1 {
                      margin: 0 0 8px;
                      font-size: 2rem;
                    }
                    .hero p {
                      margin: 0;
                      max-width: 72ch;
                      color: rgba(249, 250, 251, 0.9);
                    }
                    .summary-grid, .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
                      gap: 16px;
                      margin-top: 24px;
                    }
                    .summary-card, .meta-card, .result-card {
                      background: var(--panel);
                      border: 1px solid var(--border);
                      border-radius: 18px;
                      box-shadow: var(--shadow);
                    }
                    .summary-card, .meta-card {
                      padding: 18px;
                    }
                    .summary-card .label, .meta-card span {
                      display: block;
                      font-size: 0.82rem;
                      text-transform: uppercase;
                      letter-spacing: 0.08em;
                      color: var(--muted);
                    }
                    .summary-card strong, .meta-card strong {
                      display: block;
                      margin-top: 8px;
                      font-size: 1.5rem;
                    }
                    .summary-card.passed strong { color: var(--passed); }
                    .summary-card.failed strong { color: var(--failed); }
                    .summary-card.skipped strong { color: var(--skipped); }
                    .summary-card.neutral strong { color: var(--neutral); }
                    .results {
                      margin-top: 28px;
                      display: grid;
                      gap: 18px;
                    }
                    .section-title {
                      margin: 32px 0 12px;
                      font-size: 1.25rem;
                    }
                    .result-card {
                      overflow: hidden;
                    }
                    .result-header {
                      display: flex;
                      flex-wrap: wrap;
                      justify-content: space-between;
                      gap: 12px;
                      padding: 18px 20px 14px;
                      border-bottom: 1px solid #efe7da;
                    }
                    .result-header h2 {
                      margin: 0;
                      font-size: 1.05rem;
                    }
                    .result-header .subtitle {
                      margin-top: 4px;
                      color: var(--muted);
                      font-size: 0.92rem;
                    }
                    .status-badge {
                      align-self: flex-start;
                      padding: 8px 12px;
                      border-radius: 999px;
                      font-size: 0.78rem;
                      letter-spacing: 0.06em;
                      text-transform: uppercase;
                      font-weight: 700;
                      color: white;
                    }
                    .status-passed { background: var(--passed); }
                    .status-failed { background: var(--failed); }
                    .status-skipped { background: var(--skipped); }
                    .result-body {
                      padding: 18px 20px 22px;
                    }
                    .info-grid {
                      display: grid;
                      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
                      gap: 12px;
                      margin-bottom: 14px;
                    }
                    .info-tile {
                      background: #fbf7f1;
                      border: 1px solid #eadfce;
                      border-radius: 14px;
                      padding: 12px 14px;
                    }
                    .info-tile span {
                      display: block;
                      font-size: 0.78rem;
                      color: var(--muted);
                      text-transform: uppercase;
                      letter-spacing: 0.06em;
                    }
                    .info-tile strong {
                      display: block;
                      margin-top: 6px;
                      word-break: break-word;
                    }
                    details {
                      margin-top: 14px;
                      background: #fcfaf6;
                      border: 1px solid #ece2d3;
                      border-radius: 14px;
                      padding: 12px 14px;
                    }
                    summary {
                      cursor: pointer;
                      font-weight: 700;
                    }
                    pre {
                      white-space: pre-wrap;
                      word-break: break-word;
                      margin: 12px 0 0;
                      padding: 14px;
                      background: #1f2933;
                      color: #f9fafb;
                      border-radius: 12px;
                      overflow: auto;
                    }
                    .links {
                      display: flex;
                      flex-wrap: wrap;
                      gap: 10px;
                      margin-top: 8px;
                    }
                    .links a {
                      display: inline-flex;
                      align-items: center;
                      padding: 9px 12px;
                      border-radius: 999px;
                      text-decoration: none;
                      border: 1px solid #c9d4da;
                      color: #14323f;
                      background: #eef5f7;
                      font-weight: 600;
                    }
                    .empty-state {
                      margin-top: 28px;
                      padding: 24px;
                      background: var(--panel);
                      border: 1px dashed var(--border);
                      border-radius: 20px;
                      color: var(--muted);
                    }
                    @media (max-width: 640px) {
                      .container { width: min(100%% - 20px, 1200px); }
                      .hero { padding: 22px; border-radius: 20px; }
                      .result-header, .result-body { padding-left: 16px; padding-right: 16px; }
                    }
                  </style>
                </head>
                <body>
                  <div class="container">
                    <section class="hero">
                      <h1>TestNG Execution Report</h1>
                      <p>Custom HTML dashboard for Playwright + TestNG execution with suite summaries, parameter visibility, failure details, and artifact links.</p>
                    </section>
                    %s
                    %s
                    <h2 class="section-title">Test Results</h2>
                    <section class="results">
                      %s
                    </section>
                  </div>
                </body>
                </html>
                """.formatted(summaryCards, executionMeta, resultRows.isBlank()
                ? "<div class=\"empty-state\">No TestNG results were available for this execution.</div>"
                : resultRows);
    }

    private String buildResultCard(ReportEntry entry) {
        String logs = entry.logs().isEmpty()
                ? "<p class=\"subtitle\">No Reporter logs captured.</p>"
                : "<pre>%s</pre>".formatted(escapeHtml(String.join(System.lineSeparator(), entry.logs())));

        String exceptionBlock = entry.stackTrace() == null || entry.stackTrace().isBlank()
                ? ""
                : """
                  <details>
                    <summary>Exception</summary>
                    <pre>%s</pre>
                  </details>
                  """.formatted(escapeHtml(entry.stackTrace()));

        String parameterBlock = """
                <div class="info-tile">
                  <span>Parameters</span>
                  <strong>%s</strong>
                </div>
                """.formatted(escapeHtml(entry.parameters()));

        String links = buildArtifactLinks(entry);

        return """
                <article class="result-card">
                  <div class="result-header">
                    <div>
                      <h2>%s</h2>
                      <div class="subtitle">%s</div>
                    </div>
                    <span class="status-badge status-%s">%s</span>
                  </div>
                  <div class="result-body">
                    <div class="info-grid">
                      <div class="info-tile">
                        <span>Suite</span>
                        <strong>%s</strong>
                      </div>
                      <div class="info-tile">
                        <span>Class</span>
                        <strong>%s</strong>
                      </div>
                      <div class="info-tile">
                        <span>Start</span>
                        <strong>%s</strong>
                      </div>
                      <div class="info-tile">
                        <span>Duration</span>
                        <strong>%s</strong>
                      </div>
                      %s
                    </div>
                    %s
                    <details>
                      <summary>Execution Log</summary>
                      %s
                    </details>
                    %s
                  </div>
                </article>
                """.formatted(
                escapeHtml(entry.methodName()),
                escapeHtml(entry.testName()),
                entry.status().toLowerCase(Locale.ROOT),
                escapeHtml(entry.status()),
                escapeHtml(entry.suiteName()),
                escapeHtml(entry.className()),
                escapeHtml(DATE_TIME_FORMAT.format(Instant.ofEpochMilli(entry.startMillis()))),
                escapeHtml(entry.duration()),
                parameterBlock,
                links,
                logs,
                exceptionBlock
        );
    }

    private String buildArtifactLinks(ReportEntry entry) {
        List<String> links = new ArrayList<>();
        if (entry.screenshotPath() != null) {
            links.add(linkTag("Screenshot", entry.screenshotPath()));
        }
        if (entry.tracePath() != null) {
            links.add(linkTag("Trace", entry.tracePath()));
        }

        return links.isEmpty()
                ? ""
                : "<div class=\"links\">%s</div>".formatted(String.join("", links));
    }

    private String linkTag(String label, String absolutePath) {
        Path reportPath = FrameworkConstants.TESTNG_REPORT_DIR.resolve("index.html");
        Path targetPath = Path.of(absolutePath);
        Path relativePath = reportPath.getParent().toAbsolutePath().normalize()
                .relativize(targetPath.toAbsolutePath().normalize());
        return "<a href=\"%s\" target=\"_blank\">%s</a>".formatted(
                escapeHtml(relativePath.toString().replace("\\", "/")),
                escapeHtml(label)
        );
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private record ReportEntry(
            String suiteName,
            String testName,
            String className,
            String methodName,
            String status,
            long startMillis,
            long endMillis,
            String duration,
            String parameters,
            List<String> logs,
            String stackTrace,
            String screenshotPath,
            String tracePath
    ) {

        private static ReportEntry from(String suiteName, String status, ITestResult result) {
            String testName = result.getTestContext().getName();
            ITestNGMethod method = result.getMethod();
            String className = method.getRealClass().getSimpleName();
            String qualifiedMethodName = method.getMethodName();
            String parameters = formatParameters(result.getParameters());
            String logs = String.join(System.lineSeparator(), Reporter.getOutput(result));

            return new ReportEntry(
                    suiteName,
                    testName,
                    className,
                    qualifiedMethodName,
                    status,
                    result.getStartMillis(),
                    result.getEndMillis(),
                    formatDuration(result.getEndMillis() - result.getStartMillis()),
                    parameters,
                    logs.isBlank() ? List.of() : List.of(logs.split("\\R")),
                    result.getThrowable() == null ? null : stackTraceOf(result.getThrowable()),
                    stringAttribute(result, "screenshotPath"),
                    stringAttribute(result, "tracePath")
            );
        }

        private static String stringAttribute(ITestResult result, String name) {
            Object attribute = result.getAttribute(name);
            return attribute == null ? null : attribute.toString();
        }

        private static String formatParameters(Object[] parameters) {
            if (parameters == null || parameters.length == 0) {
                return "No parameters";
            }

            return java.util.Arrays.stream(parameters)
                    .map(parameter -> parameter == null ? "null" : parameter.toString())
                    .collect(Collectors.joining(" | "));
        }

        private static String stackTraceOf(Throwable throwable) {
            StringBuilder stackTrace = new StringBuilder(throwable.toString()).append(System.lineSeparator());
            for (StackTraceElement element : throwable.getStackTrace()) {
                stackTrace.append("    at ").append(element).append(System.lineSeparator());
            }
            return stackTrace.toString().trim();
        }

        private static String formatDuration(long millis) {
            Duration duration = Duration.ofMillis(Math.max(millis, 0));
            long minutes = duration.toMinutes();
            long seconds = duration.minusMinutes(minutes).toSeconds();
            long remainingMillis = duration.minusMinutes(minutes).minusSeconds(seconds).toMillis();
            return "%dm %02ds %03dms".formatted(minutes, seconds, remainingMillis);
        }
    }

    private record ReportSummary(int total, int passed, int failed, int skipped, String passRate, String durationText) {

        private static ReportSummary from(List<ReportEntry> entries) {
            int total = entries.size();
            int passed = (int) entries.stream().filter(entry -> "PASSED".equals(entry.status())).count();
            int failed = (int) entries.stream().filter(entry -> "FAILED".equals(entry.status())).count();
            int skipped = (int) entries.stream().filter(entry -> "SKIPPED".equals(entry.status())).count();

            long totalDuration = entries.stream()
                    .mapToLong(entry -> Math.max(entry.endMillis() - entry.startMillis(), 0))
                    .sum();

            String passRate = total == 0 ? "0%" : "%.0f%%".formatted((passed * 100.0) / total);
            String durationText = ReportEntry.formatDuration(totalDuration);
            return new ReportSummary(total, passed, failed, skipped, passRate, durationText);
        }
    }
}
