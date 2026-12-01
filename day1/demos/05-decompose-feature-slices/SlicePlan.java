import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

/**
 * Demo - Decompose a Broad Feature into Agent-Sized Slices
 * Day 1 - Session 5
 *
 * Goal: Show that a slice plan with bounded scope, dependencies, testable outcomes and a
 * recovery path can be checked by a program, and that a single broad "do everything" slice
 * is rejected for specific reasons.
 *
 * The program reads a slice plan, validates each slice, orders the slices into assignment
 * waves from their dependencies, and (with --run) executes each testable outcome in the
 * sample repository to show that it is red before the work starts.
 *
 * Offline. Needs JDK 21 or newer. No build step and no API key.
 *
 * Run (from the build-ai-agents repo root):
 *   java day1/demos/05-decompose-feature-slices/SlicePlan.java day1/demos/05-decompose-feature-slices/slices-too-broad.txt
 *   java day1/demos/05-decompose-feature-slices/SlicePlan.java day1/demos/05-decompose-feature-slices/slices-spending-limits.txt
 * Optional, checks edited files exist and runs each outcome command in a repository snapshot:
 *   ... slices-spending-limits.txt --repo ../build-ai-agents-companion/day1/lab5_1_issue-refactoring-clinic/start --run
 */
public class SlicePlan {

    /** Course heuristic only. GitHub publishes no sweet spot for files per task. */
    static final int MAX_FILES_PER_AGENT_SLICE = 4;

    static final List<String> OWNERS = List.of("agent-only", "human-only", "collaborative");

    static final List<String> COMMAND_STARTS = List.of("mvn", "./mvnw", "java");

    static final int RUN_TIMEOUT_SECONDS = 300;

    record Slice(String id, String title, String owner, List<String> depends, List<String> files,
            String outcome, String recovery) {

        boolean needsCommand() {
            return !owner.equals("human-only");
        }
    }

    public static void main(String[] args) throws Exception {
        Path plan = null;
        Path repo = null;
        boolean run = false;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--repo" -> repo = Path.of(args[++i]);
                case "--run" -> run = true;
                default -> plan = Path.of(args[i]);
            }
        }
        if (plan == null) {
            System.err.println("Usage: java SlicePlan.java <plan.txt> [--repo <dir>] [--run]");
            System.exit(2);
        }
        if (run && repo == null) {
            System.err.println("--run needs --repo <dir>");
            System.exit(2);
        }

        List<Slice> slices = parse(Files.readString(plan, StandardCharsets.UTF_8));
        printPlan(plan, slices);
        List<String> findings = validate(slices, repo);
        printFindings(findings);
        printWaves(slices);
        if (run) {
            runOutcomes(slices, repo);
        }
        boolean accepted = findings.isEmpty();
        System.out.println();
        System.out.println("Verdict: " + (accepted ? "ACCEPTED, ready to turn into issues" : "REJECTED, " + findings.size() + " finding(s) to fix"));
        System.out.println(accepted
                ? "Takeaway: each slice fits one pull request, has a command that proves it, and says what to do when it goes wrong."
                : "Takeaway: a plan the agent cannot verify or the reviewer cannot recover from is not ready to assign.");
        System.exit(accepted ? 0 : 1);
    }

    // ---- parsing ----

    static List<Slice> parse(String text) {
        List<Slice> out = new ArrayList<>();
        Map<String, String> block = new LinkedHashMap<>();
        for (String raw : text.split("\\R")) {
            String line = raw.strip();
            if (line.startsWith("#")) {
                continue;
            }
            if (line.isEmpty()) {
                if (!block.isEmpty()) {
                    out.add(toSlice(block));
                    block = new LinkedHashMap<>();
                }
                continue;
            }
            int colon = line.indexOf(':');
            if (colon > 0) {
                block.put(line.substring(0, colon).strip().toLowerCase(Locale.ROOT), line.substring(colon + 1).strip());
            }
        }
        if (!block.isEmpty()) {
            out.add(toSlice(block));
        }
        return out;
    }

    static Slice toSlice(Map<String, String> b) {
        List<String> depends = new ArrayList<>();
        String d = b.getOrDefault("depends", "none");
        if (!d.equalsIgnoreCase("none") && !d.isBlank()) {
            for (String part : d.split(",")) {
                depends.add(part.strip());
            }
        }
        List<String> files = new ArrayList<>();
        String f = b.getOrDefault("files", "");
        if (!f.isBlank()) {
            for (String part : f.split(";")) {
                files.add(part.strip());
            }
        }
        return new Slice(b.getOrDefault("id", "?"), b.getOrDefault("title", ""), b.getOrDefault("owner", ""),
                depends, files, b.getOrDefault("outcome", ""), b.getOrDefault("recovery", ""));
    }

    // ---- validation ----

    static List<String> validate(List<Slice> slices, Path repo) {
        List<String> findings = new ArrayList<>();
        Map<String, Slice> byId = new LinkedHashMap<>();
        for (Slice s : slices) {
            if (byId.put(s.id(), s) != null) {
                findings.add(s.id() + ": duplicate slice id");
            }
        }
        for (Slice s : slices) {
            if (!OWNERS.contains(s.owner())) {
                findings.add(s.id() + ": owner must be one of " + OWNERS + ", found '" + s.owner() + "'");
            }
            for (String dep : s.depends()) {
                if (!byId.containsKey(dep)) {
                    findings.add(s.id() + ": depends on unknown slice " + dep);
                }
            }
            if (s.owner().equals("agent-only") && s.files().size() > MAX_FILES_PER_AGENT_SLICE) {
                findings.add(s.id() + ": names " + s.files().size() + " files, above the course limit of "
                        + MAX_FILES_PER_AGENT_SLICE + " for one agent task. Split it into slices that each fit one pull request");
            }
            if (s.owner().equals("agent-only") && s.files().isEmpty()) {
                findings.add(s.id() + ": an agent slice must name the files the agent may change");
            }
            if (s.needsCommand() && !startsWithCommand(s.outcome())) {
                findings.add(s.id() + ": outcome '" + s.outcome() + "' is not a command that gives pass or fail. Start it with "
                        + COMMAND_STARTS);
            }
            if (!s.needsCommand() && s.outcome().isBlank()) {
                findings.add(s.id() + ": a human decision needs a written outcome, such as the file that records it");
            }
            if (s.recovery().isBlank()) {
                findings.add(s.id() + ": no recovery path. Say what you do when the pull request is off track");
            }
            if (repo != null) {
                for (String file : s.files()) {
                    findings.addAll(checkFile(s, file, repo));
                }
            }
        }
        if (cycle(byId)) {
            findings.add("dependencies contain a cycle, so no slice can go first");
        }
        return findings;
    }

    static List<String> checkFile(Slice s, String entry, Path repo) {
        String[] parts = entry.split("\\s+", 2);
        if (parts.length != 2 || !(parts[0].equals("edit") || parts[0].equals("new"))) {
            return List.of(s.id() + ": file entry '" + entry + "' must start with 'edit' or 'new'");
        }
        Path p = repo.resolve(parts[1]);
        if (parts[0].equals("edit") && !Files.isRegularFile(p)) {
            return List.of(s.id() + ": file to edit does not exist in the repository: " + parts[1]);
        }
        if (parts[0].equals("new") && (p.getParent() == null || !Files.isDirectory(p.getParent()))) {
            return List.of(s.id() + ": folder for new file does not exist: " + parts[1]);
        }
        return List.of();
    }

    static boolean startsWithCommand(String outcome) {
        if (outcome.isBlank()) {
            return false;
        }
        String first = outcome.strip().split("\\s+")[0];
        return COMMAND_STARTS.contains(first);
    }

    static boolean cycle(Map<String, Slice> byId) {
        Map<String, Integer> state = new LinkedHashMap<>();
        for (String id : byId.keySet()) {
            if (visit(id, byId, state)) {
                return true;
            }
        }
        return false;
    }

    static boolean visit(String id, Map<String, Slice> byId, Map<String, Integer> state) {
        Integer st = state.get(id);
        if (st != null) {
            return st == 1;
        }
        state.put(id, 1);
        Slice s = byId.get(id);
        if (s != null) {
            for (String dep : s.depends()) {
                if (byId.containsKey(dep) && visit(dep, byId, state)) {
                    return true;
                }
            }
        }
        state.put(id, 2);
        return false;
    }

    // ---- ordering ----

    static Map<Integer, List<Slice>> waves(List<Slice> slices) {
        Map<String, Slice> byId = new LinkedHashMap<>();
        slices.forEach(s -> byId.putIfAbsent(s.id(), s));
        Map<String, Integer> level = new LinkedHashMap<>();
        Map<Integer, List<Slice>> out = new TreeMap<>();
        for (Slice s : byId.values()) {
            int l = levelOf(s, byId, level, 0);
            out.computeIfAbsent(l, k -> new ArrayList<>()).add(s);
        }
        return out;
    }

    static int levelOf(Slice s, Map<String, Slice> byId, Map<String, Integer> memo, int depth) {
        if (memo.containsKey(s.id())) {
            return memo.get(s.id());
        }
        int level = 1;
        if (depth <= byId.size()) {
            for (String dep : s.depends()) {
                Slice d = byId.get(dep);
                if (d != null) {
                    level = Math.max(level, levelOf(d, byId, memo, depth + 1) + 1);
                }
            }
        }
        memo.put(s.id(), level);
        return level;
    }

    // ---- output ----

    static void printPlan(Path plan, List<Slice> slices) {
        System.out.println("--- Plan: " + plan.getFileName() + " (" + slices.size() + " slice" + (slices.size() == 1 ? "" : "s") + ") ---");
        System.out.printf("%-4s %-14s %-10s %-5s %s%n", "ID", "OWNER", "DEPENDS", "FILES", "TITLE");
        for (Slice s : slices) {
            System.out.printf("%-4s %-14s %-10s %-5d %s%n", s.id(), s.owner(),
                    s.depends().isEmpty() ? "none" : String.join(",", s.depends()), s.files().size(), s.title());
        }
    }

    static void printFindings(List<String> findings) {
        System.out.println();
        System.out.println("--- Findings ---");
        if (findings.isEmpty()) {
            System.out.println("none");
        }
        findings.forEach(f -> System.out.println("- " + f));
    }

    static void printWaves(List<Slice> slices) {
        System.out.println();
        System.out.println("--- Assignment order (merge every pull request in a wave before assigning the next wave) ---");
        waves(slices).forEach((level, list) -> {
            StringBuilder sb = new StringBuilder("Wave " + level + ": ");
            for (int i = 0; i < list.size(); i++) {
                Slice s = list.get(i);
                sb.append(i == 0 ? "" : ", ").append(s.id()).append(" (").append(s.owner()).append(")");
            }
            System.out.println(sb);
        });
    }

    // ---- executing outcomes ----

    static void runOutcomes(List<Slice> slices, Path repo) throws InterruptedException {
        System.out.println();
        System.out.println("--- Outcome commands run in " + repo.toAbsolutePath().normalize() + " ---");
        for (Slice s : slices) {
            if (!s.needsCommand() || !startsWithCommand(s.outcome())) {
                continue;
            }
            try {
                boolean windows = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
                ProcessBuilder pb = windows ? new ProcessBuilder("cmd", "/c", s.outcome()) : new ProcessBuilder("sh", "-c", s.outcome());
                pb.directory(repo.toFile());
                pb.redirectErrorStream(true);
                Process p = pb.start();
                String output = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                if (!p.waitFor(RUN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    p.destroyForcibly();
                    System.out.println(s.id() + ": TIMED OUT  " + s.outcome());
                } else if (p.exitValue() == 0) {
                    System.out.println(s.id() + ": green before the work  " + s.outcome());
                } else if (output.contains("No tests matching pattern") || output.contains("No tests were executed")) {
                    System.out.println(s.id() + ": red before the work, as expected (the test does not exist yet)  " + s.outcome());
                } else {
                    System.out.println(s.id() + ": BROKEN command  " + s.outcome());
                }
            } catch (IOException e) {
                System.out.println(s.id() + ": could not start  " + s.outcome() + " :: " + e.getMessage());
            }
        }
    }
}
