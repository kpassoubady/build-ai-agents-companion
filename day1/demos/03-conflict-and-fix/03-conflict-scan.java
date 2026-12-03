/**
 * Demo - Scan AGENTS.md and copilot-instructions.md for Contradictions
 * Day 1 - Session 3
 *
 * Goal: Show a contradiction between the two instruction files as a concrete, located line,
 * and show it disappear after the line is deleted.
 *
 * The scan reads AGENTS.md and .github/copilot-instructions.md in a folder and applies three checks:
 * different build tools named in backticks, AGENTS.md permitting a dependency or test library
 * that the instructions file forbids, and two different rules for naming test methods.
 * It reports and never picks a winner, because VS Code defines no general precedence between
 * the two files.
 *
 * No API key needed. Requires JDK 21. Synthetic fixtures only.
 *
 * Run: java day1/demos/03-conflict-and-fix/03-conflict-scan.java [folder]
 *   (from the companion repo root; default folder is day1/demos/03-conflict-and-fix/fixtures)
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class ConflictScan {

    static final String DEFAULT_FOLDER = "day1/demos/03-conflict-and-fix/fixtures";
    static final Pattern BACKTICK = Pattern.compile("`([^`]+)`");
    static final Pattern BUILD_TOOL = Pattern.compile("^(mvn|\\./mvnw|mvnw|gradle|\\./gradlew)\\b");
    static final Pattern FORBIDS_DEPENDENCIES =
            Pattern.compile("(do not|don't|never)\\s+add\\s+(new\\s+)?(dependenc|librar)", Pattern.CASE_INSENSITIVE);
    static final Pattern PERMITS_DEPENDENCIES =
            Pattern.compile("assertj|mockito|hamcrest|\\badd\\b.*(librar|dependenc)", Pattern.CASE_INSENSITIVE);
    static final Pattern TEST_NAMING =
            Pattern.compile("test method names?|name (your )?test (method|name)s?|name tests", Pattern.CASE_INSENSITIVE);
    static final Pattern PROHIBITION =
            Pattern.compile("\\b(do not|don't|never|without approval|no new)\\b", Pattern.CASE_INSENSITIVE);

    public static void main(String[] args) throws IOException {
        Path folder = Path.of(args.length > 0 ? args[0] : DEFAULT_FOLDER);
        Path agentsFile = folder.resolve("AGENTS.md");
        Path instructionsFile = folder.resolve(".github/copilot-instructions.md");
        List<String> agents = Files.readAllLines(agentsFile);
        List<String> instructions = Files.readAllLines(instructionsFile);

        System.out.println("--- Scanning " + agentsFile + " against " + instructionsFile + " ---");
        List<String> conflicts = new ArrayList<>();
        conflicts.addAll(buildToolConflicts(agents, instructions));
        conflicts.addAll(dependencyConflicts(agents, instructions));
        conflicts.addAll(testNamingConflicts(agents, instructions));

        if (conflicts.isEmpty()) {
            System.out.println("No contradictions found.");
            System.out.println();
            System.out.println("Takeaway: each rule now has one home, so the combined context no longer asks for two things.");
            return;
        }
        conflicts.forEach(System.out::println);
        System.out.println();
        System.out.println("Takeaway: " + conflicts.size()
                + " contradiction(s). Delete one side; the files are combined, not ranked.");
        System.exit(1);
    }

    static Set<String> buildTools(List<String> lines) {
        Set<String> tools = new TreeSet<>();
        for (String line : lines) {
            Matcher m = BACKTICK.matcher(line);
            while (m.find()) {
                Matcher tool = BUILD_TOOL.matcher(m.group(1));
                if (tool.find()) {
                    tools.add(tool.group(1).replace("./", "").replace("w", ""));
                }
            }
        }
        return tools;
    }

    static List<String> buildToolConflicts(List<String> agents, List<String> instructions) {
        Set<String> a = buildTools(agents);
        Set<String> i = buildTools(instructions);
        if (a.isEmpty() || i.isEmpty() || a.equals(i)) {
            return List.of();
        }
        return List.of("CONFLICT build tool: AGENTS.md uses " + a + " but copilot-instructions.md uses " + i);
    }

    static List<String> testNamingConflicts(List<String> agents, List<String> instructions) {
        List<String> out = new ArrayList<>();
        for (int n = 0; n < agents.size(); n++) {
            if (!TEST_NAMING.matcher(agents.get(n)).find()) {
                continue;
            }
            for (int m = 0; m < instructions.size(); m++) {
                if (TEST_NAMING.matcher(instructions.get(m)).find()
                        && !agents.get(n).trim().equals(instructions.get(m).trim())) {
                    out.add("CONFLICT test naming: AGENTS.md line " + (n + 1) + " [" + agents.get(n).trim()
                            + "] gives a different rule than copilot-instructions.md line " + (m + 1) + " ["
                            + instructions.get(m).trim() + "]");
                }
            }
        }
        return out;
    }

    static List<String> dependencyConflicts(List<String> agents, List<String> instructions) {
        boolean forbidden = instructions.stream().anyMatch(l -> FORBIDS_DEPENDENCIES.matcher(l).find());
        List<String> out = new ArrayList<>();
        if (!forbidden) {
            return out;
        }
        for (int n = 0; n < agents.size(); n++) {
            String line = agents.get(n);
            if (PERMITS_DEPENDENCIES.matcher(line).find() && !PROHIBITION.matcher(line).find()) {
                out.add("CONFLICT dependencies: AGENTS.md line " + (n + 1) + " [" + line.trim()
                        + "] needs a new dependency, but copilot-instructions.md forbids adding one");
            }
        }
        return out;
    }
}
