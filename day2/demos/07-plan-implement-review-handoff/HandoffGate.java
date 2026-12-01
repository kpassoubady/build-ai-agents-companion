/**
 * Demo - Plan, Implement, Review Across Agents
 * Day 2 - Session 7
 *
 * Goal: show the evidence a developer inspects at each transition between a planner, an implementer and a reviewer
 * that only share a plan file at an explicit path.
 *
 * HandoffGate is an illustration written by the course authors. It reads the files the agents leave behind and
 * checks them. It is not Copilot output, not a GitHub or VS Code feature, and not agent-hub code. It never calls a model.
 *
 * Commands (run from the repository root, Java 21, no build step):
 *   java HandoffGate.java check-plan <plan.md> --project <dir>
 *   java HandoffGate.java approve <plan.md> --stage <name> --by <name> --log <approvals.md>
 *   java HandoffGate.java verify-approval <plan.md> --log <approvals.md>
 *   java HandoffGate.java check-scope <plan.md> --baseline <dir> --project <dir>
 *   java HandoffGate.java check-agent <agent.md> --forbid edit,execute
 *   java HandoffGate.java check-review <review.md> --plan <plan.md>
 *
 * No API key needed. Exit code 0 means every check passed, 1 means at least one failed, 2 means bad usage.
 */

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class HandoffGate {

    private static final List<String> PLAN_SECTIONS = List.of(
            "goal", "acceptance criteria", "files to change", "out of scope", "decisions", "open questions");
    private static final Set<String> IGNORED_DIRS = Set.of("target", ".git", "plans");

    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            usage();
        }
        String command = args[0];
        Path file = Path.of(args[1]);
        Map<String, String> options = parseOptions(Arrays.copyOfRange(args, 2, args.length));
        switch (command) {
            case "check-plan" -> checkPlan(file, Path.of(require(options, "--project")));
            case "approve" -> approve(file, require(options, "--stage"), require(options, "--by"), Path.of(require(options, "--log")));
            case "verify-approval" -> verifyApproval(file, Path.of(require(options, "--log")));
            case "check-scope" -> checkScope(file, Path.of(require(options, "--baseline")), Path.of(require(options, "--project")));
            case "check-agent" -> checkAgent(file, List.of(options.getOrDefault("--forbid", "").split(",")));
            case "check-review" -> checkReview(file, Path.of(require(options, "--plan")));
            default -> usage();
        }
        System.out.println();
        System.out.println(failures == 0 ? "RESULT: PASS" : "RESULT: REJECTED, " + failures + " finding(s)");
        System.exit(failures == 0 ? 0 : 1);
    }

    // ---- transition 1: planner to implementer -------------------------------------------------------------

    static void checkPlan(Path planFile, Path project) throws IOException {
        System.out.println("Inspecting plan: " + planFile);
        String text = read(planFile);
        Map<String, List<String>> sections = sections(text);
        check(!text.contains("<!--"), "no HTML comments", "guidance hidden in a comment is not visible text");
        for (String name : PLAN_SECTIONS) {
            check(sections.containsKey(name), "section present: " + name, "add a '## " + name + "' section");
        }
        List<String> criteria = sections.getOrDefault("acceptance criteria", List.of());
        int count = 0;
        int withCommand = 0;
        for (int i = 0; i < criteria.size(); i++) {
            if (criteria.get(i).matches("^\\d+\\.\\s.*")) {
                count++;
                boolean found = false;
                for (int j = i + 1; j < criteria.size() && !criteria.get(j).matches("^\\d+\\.\\s.*"); j++) {
                    if (criteria.get(j).trim().matches("^Command:\\s*`[^`]+`.*")) {
                        found = true;
                    }
                }
                if (found) {
                    withCommand++;
                }
            }
        }
        check(count >= 2, "at least two numbered acceptance criteria (found " + count + ")", "number each criterion");
        check(count > 0 && withCommand == count, "every criterion has a Command line (" + withCommand + " of " + count + ")",
                "a criterion without a command cannot be checked by the next agent or by you");
        List<String> files = bullets(sections.getOrDefault("files to change", List.of()));
        check(!files.isEmpty(), "files to change are listed", "name each file the implementer may touch");
        for (String entry : files) {
            Matcher m = Pattern.compile("`([^`]+)`(.*)").matcher(entry);
            if (!m.find()) {
                check(false, "file entry readable: " + entry, "write the path in backticks");
                continue;
            }
            String path = m.group(1);
            boolean isNew = m.group(2).contains("(new file)");
            boolean exact = !path.contains("*") && !path.endsWith("/");
            check(exact, "exact path: " + path, "no wildcards or folders");
            if (exact && !isNew) {
                check(Files.exists(project.resolve(path)), "existing file found: " + path,
                        "file does not exist under " + project + "; mark new files with (new file)");
            }
        }
        check(!bullets(sections.getOrDefault("out of scope", List.of())).isEmpty(), "out of scope is stated", "name what is excluded");
        check(!bullets(sections.getOrDefault("decisions", List.of())).isEmpty(), "decisions are written down",
                "a choice made only in chat is lost at the handoff");
        List<String> open = nonBlank(sections.getOrDefault("open questions", List.of()));
        check(open.size() == 1 && open.get(0).trim().equalsIgnoreCase("none"), "open questions are empty",
                open.isEmpty() ? "write None" : open.size() + " open question(s) block approval: " + String.join(" | ", open));
    }

    static void approve(Path planFile, String stage, String by, Path log) throws IOException {
        String hash = sha256(planFile);
        String line = "- " + Instant.now() + " | " + stage + " | approved by " + by + " | " + planFile + " | sha256 " + hash + "\n";
        if (log.getParent() != null) {
            Files.createDirectories(log.getParent());
        }
        Files.writeString(log, line, StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        System.out.println("Logged to " + log + ":");
        System.out.println("  " + line.trim());
    }

    static void verifyApproval(Path planFile, Path log) throws IOException {
        System.out.println("Checking that " + planFile + " is the file that was approved");
        String hash = sha256(planFile);
        String last = null;
        if (Files.exists(log)) {
            for (String line : Files.readAllLines(log)) {
                if (line.contains(planFile.toString())) {
                    last = line;
                }
            }
        }
        check(last != null, "an approval is logged for this plan", "run approve after you have read the plan");
        if (last != null) {
            check(last.contains("sha256 " + hash), "plan content matches the approved hash",
                    "the plan changed after approval; read the change and approve again");
        }
    }

    // ---- transition 2: implementer to reviewer ------------------------------------------------------------

    static void checkScope(Path planFile, Path baseline, Path project) throws IOException {
        System.out.println("Comparing " + project + " with " + baseline);
        Map<String, List<String>> sections = sections(read(planFile));
        Set<String> allowed = new TreeSet<>();
        for (String entry : bullets(sections.getOrDefault("files to change", List.of()))) {
            Matcher m = Pattern.compile("`([^`]+)`").matcher(entry);
            if (m.find()) {
                allowed.add(m.group(1));
            }
        }
        Set<String> changed = new TreeSet<>();
        Map<String, String> before = fingerprints(baseline);
        Map<String, String> after = fingerprints(project);
        for (var entry : after.entrySet()) {
            if (!entry.getValue().equals(before.get(entry.getKey()))) {
                changed.add(entry.getKey());
            }
        }
        for (String path : before.keySet()) {
            if (!after.containsKey(path)) {
                changed.add(path);
            }
        }
        check(!changed.isEmpty(), "something changed (" + changed.size() + " file(s))", "nothing to review yet");
        for (String path : changed) {
            check(allowed.contains(path), "changed file is in the plan: " + path, "not listed under Files to change");
        }
        for (String path : allowed) {
            check(changed.contains(path), "planned file was touched: " + path, "planned but unchanged");
        }
    }

    static void checkAgent(Path agentFile, List<String> forbidden) throws IOException {
        System.out.println("Inspecting agent definition: " + agentFile);
        String text = read(agentFile);
        Matcher front = Pattern.compile("(?s)\\A---\\R(.*?)\\R---\\R(.*)").matcher(text);
        check(front.find(), "frontmatter present", "an agent file starts with a --- block");
        if (!front.find(0)) {
            return;
        }
        String yaml = front.group(1);
        String body = front.group(2);
        check(Pattern.compile("(?m)^description:\\s*\\S").matcher(yaml).find(), "description present", "required in the Copilot harness");
        Matcher tools = Pattern.compile("(?m)^tools:\\s*(.*)$").matcher(yaml);
        if (!tools.find()) {
            check(false, "tools declared", "no tools line means every tool is available");
            return;
        }
        List<String> declared = Arrays.stream(tools.group(1).replaceAll("[\\[\\]'\"]", "").split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
        System.out.println("      tools: " + declared);
        check(!declared.contains("*"), "no wildcard tool access", "'*' grants every tool");
        for (String tool : forbidden) {
            if (!tool.isBlank()) {
                check(!declared.contains(tool.trim()), "tools omit " + tool.trim(), "the tools list grants " + tool.trim());
            }
        }
        boolean saysReadOnly = body.toLowerCase().matches("(?s).*(do not edit|never edit|read-only|do not run).*");
        if (saysReadOnly && (declared.contains("edit") || declared.contains("execute"))) {
            check(false, "instructions and tools agree",
                    "the text says read-only but tools grant edit or execute; an instruction is not a boundary");
        }
        for (String key : List.of("handoffs", "agents", "target", "infer")) {
            check(!Pattern.compile("(?m)^" + key + ":").matcher(yaml).find(), "no '" + key + "' key",
                    "not accepted in the Copilot harness");
        }
    }

    // ---- transition 3: reviewer to human decision ---------------------------------------------------------

    static void checkReview(Path reviewFile, Path planFile) throws IOException {
        System.out.println("Inspecting review: " + reviewFile);
        Map<String, List<String>> review = sections(read(reviewFile));
        Map<String, List<String>> plan = sections(read(planFile));
        Set<Integer> planCriteria = new TreeSet<>();
        for (String line : plan.getOrDefault("acceptance criteria", List.of())) {
            Matcher m = Pattern.compile("^(\\d+)\\.\\s").matcher(line);
            if (m.find()) {
                planCriteria.add(Integer.parseInt(m.group(1)));
            }
        }
        List<String> findings = bullets(review.getOrDefault("findings", List.of()));
        check(!findings.isEmpty(), "findings listed", "add a '## Findings' section");
        for (String finding : findings) {
            Matcher m = Pattern.compile("\\bAC(\\d+)\\b").matcher(finding);
            boolean cited = m.find();
            check(cited && planCriteria.contains(Integer.parseInt(m.group(1))), "finding cites a plan criterion",
                    "uncited: " + shorten(finding));
        }
        check(!bullets(review.getOrDefault("could not verify", List.of())).isEmpty(), "states what it could not verify",
                "a reviewer with no gaps is not describing its own limits");
        String decision = String.join(" ", review.getOrDefault("human decision", List.of())).toLowerCase();
        check(decision.matches(".*\\b(accept|revise|reject)\\b.*"), "human decision named: accept, revise or reject",
                "the review must end with a decision for a person");
    }

    // ---- helpers ------------------------------------------------------------------------------------------

    static void check(boolean ok, String label, String why) {
        if (ok) {
            System.out.println("  PASS  " + label);
        } else {
            failures++;
            System.out.println("  FAIL  " + label);
            System.out.println("        " + why);
        }
    }

    static Map<String, List<String>> sections(String text) {
        Map<String, List<String>> map = new LinkedHashMap<>();
        String current = null;
        for (String line : text.split("\\R")) {
            if (line.startsWith("## ")) {
                current = line.substring(3).trim().toLowerCase();
                map.put(current, new ArrayList<>());
            } else if (current != null) {
                map.get(current).add(line);
            }
        }
        return map;
    }

    static List<String> bullets(List<String> lines) {
        return lines.stream().map(String::trim).filter(l -> l.startsWith("- ")).map(l -> l.substring(2)).toList();
    }

    static List<String> nonBlank(List<String> lines) {
        return lines.stream().map(String::trim).filter(l -> !l.isEmpty()).toList();
    }

    static Map<String, String> fingerprints(Path root) throws IOException {
        Map<String, String> map = new LinkedHashMap<>();
        try (Stream<Path> walk = Files.walk(root)) {
            for (Path p : (Iterable<Path>) walk.filter(Files::isRegularFile)::iterator) {
                Path rel = root.relativize(p);
                boolean ignored = false;
                for (Path part : rel) {
                    if (IGNORED_DIRS.contains(part.toString())) {
                        ignored = true;
                    }
                }
                if (!ignored) {
                    map.put(rel.toString(), sha256(p));
                }
            }
        }
        return map;
    }

    static String sha256(Path file) throws IOException {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static String read(Path file) throws IOException {
        if (!Files.exists(file)) {
            System.err.println("File not found: " + file);
            System.exit(2);
        }
        return Files.readString(file);
    }

    static String shorten(String s) {
        return s.length() > 60 ? s.substring(0, 57) + "..." : s;
    }

    static Map<String, String> parseOptions(String[] args) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < args.length; i += 2) {
            map.put(args[i], args[i + 1]);
        }
        return map;
    }

    static String require(Map<String, String> options, String key) {
        String value = options.get(key);
        if (value == null) {
            System.err.println("Missing option " + key);
            System.exit(2);
        }
        return value;
    }

    static void usage() {
        System.err.println("Usage: java HandoffGate.java <check-plan|approve|verify-approval|check-scope|check-agent|check-review> <file> [options]");
        System.exit(2);
    }
}
