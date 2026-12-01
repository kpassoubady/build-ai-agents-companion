import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Acceptance check for Lab 5.1: Issue Refactoring Clinic.
 *
 * Goal: decide whether a Markdown issue is ready to assign to the Copilot cloud agent.
 *
 * Static checks (always run): title, no HTML comments, no placeholders, required sections,
 * assumptions, allowed files that exist, exactly three numbered criteria, a command on each
 * criterion, no vague wording, and at least one non-goal.
 *
 * With --run, every criterion command is executed in the repository folder. A command that
 * runs and is green, or runs and is red only because the new tests do not exist yet, counts
 * as runnable. A command that cannot start or fails for another reason counts as broken.
 * With --expect-red (use it on the unmodified repository), at least one command must be red
 * before the work starts, because a command that is already green proves nothing about the
 * new behavior.
 *
 * Run from the repository root (JDK 21 or newer, no build step):
 *   java tools/CheckIssue.java issue/my-issue.md
 *   java tools/CheckIssue.java issue/my-issue.md --run
 *   java tools/CheckIssue.java ../solution/issue/agent-ready-issue.md --repo ../solution --run
 *
 * Exit code 0 when every check passes, 1 otherwise.
 */
public class CheckIssue {

    static final List<String> REQUIRED_SECTIONS =
            List.of("Problem", "Assumptions", "Allowed files", "Acceptance criteria", "Non-goals");

    static final List<String> ALLOWED_EXECUTABLES = List.of("mvn", "./mvnw", "mvnw", "mvnw.cmd", "java");

    static final Pattern VAGUE = Pattern.compile(
            "\\b(better|faster|fast|quick|quickly|nicer|nice|clean|cleaner|properly|robust|gracefully|"
                    + "user[- ]friendly|intuitive|improve|improved|appropriate|as needed|etc|good|easy|easier|"
                    + "everyone|all users)\\b",
            Pattern.CASE_INSENSITIVE);

    static final int RUN_TIMEOUT_SECONDS = 300;

    static final String RED_MARK = "currently red";

    record Check(String name, boolean ok, String detail) {}

    public static void main(String[] args) throws Exception {
        Path issueFile = null;
        Path repo = Path.of(".");
        boolean run = false;
        boolean expectRed = false;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--run" -> run = true;
                case "--expect-red" -> {
                    run = true;
                    expectRed = true;
                }
                case "--repo" -> repo = Path.of(args[++i]);
                default -> issueFile = Path.of(args[i]);
            }
        }
        if (issueFile == null) {
            System.err.println("Usage: java tools/CheckIssue.java <issue.md> [--repo <dir>] [--run] [--expect-red]");
            System.exit(2);
        }

        String text = Files.readString(issueFile, StandardCharsets.UTF_8);
        List<Check> checks = new ArrayList<>(staticChecks(text, repo));
        if (run) {
            List<Check> runs = runChecks(text, repo);
            checks.addAll(runs);
            if (expectRed) {
                long red = runs.stream().filter(c -> c.detail().contains(RED_MARK)).count();
                checks.add(new Check("red-before-work", red >= 1,
                        red >= 1 ? red + " command(s) are red before the work, so they can detect the new behavior"
                                : "every command is already green on the unmodified repository, so none can prove the new behavior"));
            }
        }

        System.out.println("Checking " + issueFile + " against repository " + repo.toAbsolutePath().normalize());
        long failed = checks.stream().filter(c -> !c.ok()).count();
        for (Check c : checks) {
            System.out.printf("[%s] %-22s %s%n", c.ok() ? "PASS" : "FAIL", c.name(), c.detail());
        }
        System.out.println();
        System.out.println(failed == 0
                ? "RESULT: PASS (" + checks.size() + " checks)"
                : "RESULT: FAIL (" + failed + " of " + checks.size() + " checks failed)");
        System.exit(failed == 0 ? 0 : 1);
    }

    static List<Check> staticChecks(String text, Path repo) {
        List<Check> out = new ArrayList<>();

        String title = findTitle(text);
        boolean titleOk = title != null && !title.contains("[REPLACE") && title.trim().split("\\s+").length >= 4;
        out.add(new Check("title", titleOk,
                title == null ? "no title found (add a first line starting with '# ')" : "\"" + title + "\""));

        out.add(new Check("no-html-comments", !text.contains("<!--"),
                text.contains("<!--")
                        ? "an HTML comment was found; the agent does not receive HTML comments, so move that text into visible Markdown"
                        : "none found"));

        long placeholders = text.lines().filter(l -> l.contains("[REPLACE")).count();
        out.add(new Check("no-placeholders", placeholders == 0,
                placeholders == 0 ? "none left" : placeholders + " line(s) still contain [REPLACE ...]"));

        List<String> missing = new ArrayList<>();
        for (String s : REQUIRED_SECTIONS) {
            if (section(text, s) == null) {
                missing.add(s);
            }
        }
        out.add(new Check("sections", missing.isEmpty(),
                missing.isEmpty() ? "all five sections present" : "missing: " + String.join(", ", missing)));

        String problem = section(text, "Problem");
        int problemWords = problem == null ? 0 : problem.trim().isEmpty() ? 0 : problem.trim().split("\\s+").length;
        out.add(new Check("problem", problemWords >= 15 && (problem == null || !problem.contains("[REPLACE")),
                problemWords + " words (need at least 15 and no placeholder)"));

        List<String> assumptions = bullets(section(text, "Assumptions"));
        out.add(new Check("assumptions", !assumptions.isEmpty() && noPlaceholder(assumptions),
                assumptions.size() + " assumption(s) listed" + (noPlaceholder(assumptions) ? "" : " (placeholder text remains)")));

        out.add(allowedFilesCheck(text, repo));

        List<Criterion> criteria = criteria(text);
        out.add(new Check("criteria-count", criteria.size() == 3,
                "found " + criteria.size() + " numbered criteria (need exactly 3)"));

        List<String> noCommand = new ArrayList<>();
        List<String> badExe = new ArrayList<>();
        List<String> vague = new ArrayList<>();
        for (Criterion c : criteria) {
            if (c.command() == null) {
                noCommand.add(String.valueOf(c.number()));
            } else if (c.command().contains("[REPLACE") || !startsWithAllowedExecutable(c.command())) {
                badExe.add(String.valueOf(c.number()));
            }
            Matcher m = VAGUE.matcher(c.text());
            if (m.find()) {
                vague.add(c.number() + " (\"" + m.group() + "\")");
            }
        }
        out.add(new Check("criteria-commands", !criteria.isEmpty() && noCommand.isEmpty() && badExe.isEmpty(),
                criteria.isEmpty() ? "no criteria to check"
                        : noCommand.isEmpty() && badExe.isEmpty()
                                ? "every criterion has a command starting with " + ALLOWED_EXECUTABLES
                                : (noCommand.isEmpty() ? "" : "no Command line on criterion " + String.join(", ", noCommand) + ". ")
                                        + (badExe.isEmpty() ? "" : "command on criterion " + String.join(", ", badExe)
                                                + " is a placeholder or does not start with " + ALLOWED_EXECUTABLES)));
        out.add(new Check("criteria-wording", !criteria.isEmpty() && vague.isEmpty() && criteria.stream().noneMatch(c -> c.text().contains("[REPLACE")),
                criteria.isEmpty() ? "no criteria to check"
                        : !vague.isEmpty() ? "vague wording in criterion " + String.join(", ", vague)
                                : criteria.stream().anyMatch(c -> c.text().contains("[REPLACE"))
                                        ? "placeholder text still in a criterion"
                                        : "no vague words in criteria"));

        List<String> nonGoals = bullets(section(text, "Non-goals"));
        out.add(new Check("non-goals", !nonGoals.isEmpty() && noPlaceholder(nonGoals),
                nonGoals.size() + " non-goal(s) listed" + (noPlaceholder(nonGoals) ? "" : " (placeholder text remains)")));
        return out;
    }

    static List<Check> runChecks(String text, Path repo) {
        List<Check> out = new ArrayList<>();
        List<Criterion> criteria = criteria(text);
        for (Criterion c : criteria) {
            String name = "run-criterion-" + c.number();
            if (c.command() == null || c.command().contains("[REPLACE") || !startsWithAllowedExecutable(c.command())) {
                out.add(new Check(name, false, "no runnable command to execute"));
                continue;
            }
            try {
                ProcessResult r = execute(c.command(), repo);
                if (r.exit() == 0) {
                    out.add(new Check(name, true, "runs, currently green: " + c.command()));
                } else if (r.output().contains("No tests matching pattern")
                        || r.output().contains("No tests were executed")) {
                    out.add(new Check(name, true,
                            "runs, " + RED_MARK + " because no matching tests exist yet (expected before the agent works): "
                                    + c.command()));
                } else {
                    out.add(new Check(name, false,
                            "command is broken (exit " + r.exit() + "): " + c.command() + " :: " + firstError(r.output())));
                }
            } catch (IOException | InterruptedException e) {
                out.add(new Check(name, false, "could not start: " + c.command() + " :: " + e.getMessage()));
            }
        }
        return out;
    }

    record ProcessResult(int exit, String output) {}

    static ProcessResult execute(String command, Path repo) throws IOException, InterruptedException {
        boolean windows = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
        ProcessBuilder pb = windows ? new ProcessBuilder("cmd", "/c", command) : new ProcessBuilder("sh", "-c", command);
        pb.directory(repo.toFile());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String output = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (!p.waitFor(RUN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            return new ProcessResult(124, output + "\ntimed out");
        }
        return new ProcessResult(p.exitValue(), output);
    }

    static String firstError(String output) {
        return output.lines().filter(l -> l.contains("ERROR") || l.contains("not found") || l.contains("Unknown"))
                .findFirst().map(String::trim).orElse("see command output");
    }

    static Check allowedFilesCheck(String text, Path repo) {
        List<String> items = bullets(section(text, "Allowed files"));
        List<String> paths = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        Pattern tick = Pattern.compile("`([^`]+)`");
        for (String item : items) {
            Matcher m = tick.matcher(item);
            if (!m.find()) {
                problems.add("no path in backticks: " + item);
                continue;
            }
            String p = m.group(1);
            paths.add(p);
            if (p.contains("[REPLACE")) {
                problems.add("placeholder path");
            } else if (p.contains("*") || p.endsWith("/")) {
                problems.add("wildcard or folder, name the file: " + p);
            } else if (item.toLowerCase(Locale.ROOT).contains("(new file)")) {
                Path parent = repo.resolve(p).getParent();
                if (parent == null || !Files.isDirectory(parent)) {
                    problems.add("new file's folder does not exist: " + p);
                }
            } else if (!Files.isRegularFile(repo.resolve(p))) {
                problems.add("file does not exist in the repository (add \"(new file)\" after the path if the agent should create it): " + p);
            }
        }
        if (paths.isEmpty() && problems.isEmpty()) {
            problems.add("no files listed");
        }
        return new Check("allowed-files", problems.isEmpty(),
                problems.isEmpty() ? paths.size() + " file(s) named, existing or in an existing folder: " + paths : String.join("; ", problems));
    }

    static boolean noPlaceholder(List<String> items) {
        return items.stream().noneMatch(s -> s.contains("[REPLACE"));
    }

    static boolean startsWithAllowedExecutable(String command) {
        String first = command.trim().split("\\s+")[0];
        return ALLOWED_EXECUTABLES.contains(first);
    }

    record Criterion(int number, String text, String command) {}

    static List<Criterion> criteria(String text) {
        String body = section(text, "Acceptance criteria");
        List<Criterion> out = new ArrayList<>();
        if (body == null) {
            return out;
        }
        Pattern numbered = Pattern.compile("^\\s*(\\d+)\\.\\s+(.*)$");
        Pattern command = Pattern.compile("Command:\\s*`([^`]+)`");
        int number = 0;
        StringBuilder current = null;
        List<StringBuilder> blocks = new ArrayList<>();
        for (String line : body.split("\\R")) {
            Matcher m = numbered.matcher(line);
            if (m.matches()) {
                current = new StringBuilder(m.group(2));
                blocks.add(current);
            } else if (current != null && !line.isBlank()) {
                current.append('\n').append(line.trim());
            }
        }
        for (StringBuilder b : blocks) {
            number++;
            String block = b.toString();
            Matcher cm = command.matcher(block);
            String cmd = cm.find() ? cm.group(1).trim() : null;
            String descriptive = block.replaceAll("Command:\\s*`[^`]+`", "").trim();
            out.add(new Criterion(number, descriptive, cmd));
        }
        return out;
    }

    static String findTitle(String text) {
        Matcher h1 = Pattern.compile("(?m)^#\\s+(.+)$").matcher(text);
        if (h1.find()) {
            return h1.group(1).trim();
        }
        Matcher fm = Pattern.compile("(?m)^title:\\s*\"?(.+?)\"?\\s*$").matcher(text);
        return fm.find() ? fm.group(1).trim() : null;
    }

    /** Returns the text under a level-2 heading, or null when the heading is absent. */
    static String section(String text, String heading) {
        Matcher m = Pattern.compile("(?mi)^##\\s+" + Pattern.quote(heading) + "\\s*$").matcher(text);
        if (!m.find()) {
            return null;
        }
        int start = m.end();
        Matcher next = Pattern.compile("(?m)^##\\s+").matcher(text);
        int end = text.length();
        if (next.find(start)) {
            end = next.start();
        }
        return text.substring(start, end);
    }

    static List<String> bullets(String body) {
        List<String> out = new ArrayList<>();
        if (body == null) {
            return out;
        }
        for (String line : body.split("\\R")) {
            String t = line.trim();
            if (t.startsWith("- ") || t.startsWith("* ")) {
                out.add(t.substring(2).trim());
            }
        }
        return out;
    }
}
