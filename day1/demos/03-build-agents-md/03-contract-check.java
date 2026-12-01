/**
 * Demo - Check an AGENTS.md Against Its Repository
 * Day 1 - Session 3
 *
 * Goal: Show that every claim in an AGENTS.md can be tested against the repository it describes.
 *
 * The check reads AGENTS.md, confirms the four contract sections exist, confirms that each path
 * in the Layout section exists on disk, runs each Maven command in the Commands section and
 * reports its real exit code, and flags task-specific text. It does not prove that Copilot loaded
 * the file; use the Customizations editor and the References section for that.
 *
 * No API key needed. Requires JDK 21 and Maven on the PATH. Synthetic project only.
 *
 * Run: java day1/demos/03-build-agents-md/03-contract-check.java [path-to-sample-repo]
 *   (from the primary repo root; default path is ../build-ai-agents-companion/sample-repo)
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class ContractCheck {

    static final String DEFAULT_REPO = "../build-ai-agents-companion/sample-repo";
    static final int MAX_LINES = 60;
    static final List<String> REQUIRED_SECTIONS = List.of("layout", "commands", "boundaries", "verification");
    static final Pattern TRANSIENT =
            Pattern.compile("issue ?#?\\d+|#\\d+|\\btodo\\b|current task|this sprint|release freeze|\\b\\d{4}-\\d{2}-\\d{2}\\b", Pattern.CASE_INSENSITIVE);
    static final Pattern BACKTICK = Pattern.compile("`([^`]+)`");

    static int failures = 0;

    public static void main(String[] args) throws Exception {
        Path repo = Path.of(args.length > 0 ? args[0] : DEFAULT_REPO).toAbsolutePath().normalize();
        Path agents = repo.resolve("AGENTS.md");
        if (!Files.isRegularFile(agents)) {
            System.out.println("FAIL  no AGENTS.md in " + repo + " (build it with Copilot first)");
            System.exit(1);
        }
        List<String> lines = Files.readAllLines(agents);
        Map<String, List<String>> sections = splitSections(lines);

        System.out.println("--- Checking " + agents + " ---");
        checkLength(lines);
        checkSections(sections);
        checkLayoutPaths(repo, sections);
        checkCommandsRun(repo, sections);
        checkTransient(lines);

        System.out.println();
        if (failures == 0) {
            System.out.println("Takeaway: every claim in this AGENTS.md was tested against the repository, and none failed.");
        } else {
            System.out.println("Takeaway: " + failures + " claim(s) did not hold. Fix the file, then run the check again.");
            System.exit(1);
        }
    }

    static Map<String, List<String>> splitSections(List<String> lines) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        String current = "(top)";
        out.put(current, new ArrayList<>());
        for (String line : lines) {
            if (line.startsWith("## ")) {
                current = line.substring(3).trim().toLowerCase(Locale.ROOT);
                out.put(current, new ArrayList<>());
            } else {
                out.get(current).add(line);
            }
        }
        return out;
    }

    static void report(boolean ok, String label, String detail) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + label + (detail.isEmpty() ? "" : "  " + detail));
        if (!ok) {
            failures++;
        }
    }

    static void checkLength(List<String> lines) {
        report(lines.size() <= MAX_LINES, "under one page", "(" + lines.size() + " lines, limit " + MAX_LINES + ")");
    }

    static void checkSections(Map<String, List<String>> sections) {
        for (String required : REQUIRED_SECTIONS) {
            boolean found = sections.keySet().stream().anyMatch(h -> h.contains(required));
            report(found, "section: " + required, "");
        }
    }

    static List<String> backticks(List<String> sectionLines) {
        List<String> tokens = new ArrayList<>();
        for (String line : sectionLines) {
            Matcher m = BACKTICK.matcher(line);
            while (m.find()) {
                tokens.add(m.group(1));
            }
        }
        return tokens;
    }

    static List<String> sectionLines(Map<String, List<String>> sections, String keyword) {
        List<String> all = new ArrayList<>();
        sections.forEach((heading, body) -> {
            if (heading.contains(keyword)) {
                all.addAll(body);
            }
        });
        return all;
    }

    static void checkLayoutPaths(Path repo, Map<String, List<String>> sections) {
        List<String> paths = backticks(sectionLines(sections, "layout")).stream()
                .filter(t -> t.contains("/") || t.endsWith(".xml"))
                .toList();
        if (paths.isEmpty()) {
            report(false, "layout names real paths", "(no backticked paths in the Layout section)");
            return;
        }
        for (String p : paths) {
            report(Files.exists(repo.resolve(p)), "layout path exists: " + p, "");
        }
    }

    static void checkCommandsRun(Path repo, Map<String, List<String>> sections) throws IOException, InterruptedException {
        List<String> commands = backticks(sectionLines(sections, "commands")).stream()
                .filter(t -> t.startsWith("mvn "))
                .toList();
        if (commands.isEmpty()) {
            report(false, "commands section has a runnable mvn command", "");
            return;
        }
        for (String command : commands) {
            List<String> cmd = new ArrayList<>();
            if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
                cmd.addAll(List.of("cmd", "/c"));
            }
            cmd.addAll(List.of(command.split("\\s+")));
            long start = System.nanoTime();
            Process process = new ProcessBuilder(cmd).directory(repo.toFile()).redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
            boolean done = process.waitFor(180, TimeUnit.SECONDS);
            if (!done) {
                process.destroyForcibly();
            }
            double seconds = (System.nanoTime() - start) / 1e9;
            int exit = done ? process.exitValue() : -1;
            report(exit == 0, "command runs: " + command, String.format("(exit %d, %.1f s)", exit, seconds));
        }
    }

    static void checkTransient(List<String> lines) {
        List<String> hits = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            if (TRANSIENT.matcher(lines.get(i)).find()) {
                hits.add((i + 1) + ": " + lines.get(i));
            }
        }
        report(hits.isEmpty(), "no task-specific text", hits.isEmpty() ? "" : hits.toString());
    }
}
