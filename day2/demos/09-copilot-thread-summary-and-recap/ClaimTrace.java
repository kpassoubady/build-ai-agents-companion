/**
 * Demo - Source-boundary check
 * Day 2 - Session 9
 *
 * Goal: show that every claim in a summary either traces to a quoted line of the supplied text or is flagged,
 * and that a summary can repeat sensitive terms that were in the source.
 *
 * What this tool does and does not do:
 *  - The CLAIMS table is built by hand. The verdict column (supported, partly, not-found) is typed by a person.
 *    This tool does NOT decide whether a claim is true and does NOT derive any verdict.
 *  - It checks citations: for supported and partly, the quote must appear on the cited source lines.
 *  - With a SUMMARY it checks coverage: every bullet of the summary must be fully covered by claim texts copied
 *    verbatim into the Claim column, and every claim must appear in the summary. Anything else is a coverage gap.
 *  - With SENSITIVE_TERMS it scans the summary for leaks.
 *
 * No Copilot licence, API key or network needed. Plain Java 21 source launcher.
 *
 * Run: java ClaimTrace.java SOURCE CLAIMS [SUMMARY [SENSITIVE_TERMS]]
 * Or:  ./run-claim-check.sh email|transcript
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClaimTrace {

    public static void main(String[] args) throws IOException {
        if (args.length < 2 || args.length > 4) {
            System.out.println("usage: java ClaimTrace.java SOURCE CLAIMS [SUMMARY [SENSITIVE_TERMS]]");
            System.exit(2);
        }
        List<String> source = Files.readAllLines(Path.of(args[0]));
        List<List<String>> rows = tableRows(Files.readAllLines(Path.of(args[1])));
        int errors = 0;
        int supported = 0;
        int partly = 0;
        int notFound = 0;

        System.out.println("--- Citations: claims against " + args[0] + " (" + source.size() + " lines) ---");
        System.out.println("WELL-FORMED = the quote is on the cited line. It does not mean the claim is right.");
        System.out.println("NOT-IN-SOURCE = the table says no line supports it. A person typed that verdict.");
        for (List<String> row : rows) {
            if (row.size() < 5) {
                System.out.println("ERROR  row has fewer than 5 columns: " + row);
                errors++;
                continue;
            }
            String id = row.get(0);
            String lines = row.get(2);
            String evidence = row.get(3);
            String verdict = row.get(4).toLowerCase(Locale.ROOT);
            String problem = verify(source, lines, evidence, verdict);
            if (problem != null) {
                errors++;
                System.out.println("ERROR  " + id + ": " + problem);
                continue;
            }
            switch (verdict) {
                case "supported" -> supported++;
                case "partly" -> partly++;
                default -> notFound++;
            }
            if (verdict.equals("not-found")) {
                System.out.println("NOT-IN-SOURCE " + id + ": not-found (no matching line)");
            } else {
                System.out.println("WELL-FORMED   " + id + ": " + verdict + " (line " + lines + ")");
            }
        }

        int gaps = 0;
        int leaks = 0;
        if (args.length >= 3) {
            List<String> summaryLines = Files.readAllLines(Path.of(args[2]));
            gaps = coverage(args[2], summaryLines, rows);
        }
        if (args.length == 4) {
            String summary = norm(String.join(" ", Files.readAllLines(Path.of(args[2]))));
            System.out.println("--- Sensitive terms repeated in " + args[2] + " ---");
            for (String term : Files.readAllLines(Path.of(args[3]))) {
                if (!term.isBlank() && summary.contains(norm(term))) {
                    leaks++;
                    System.out.println("LEAK   " + term);
                }
            }
            if (leaks == 0) {
                System.out.println("none");
            }
        }

        System.out.printf("RESULT: %d claims, %d supported, %d partly, %d not found, %d reference errors, %d coverage gaps, %d sensitive terms repeated%n",
                rows.size(), supported, partly, notFound, errors, gaps, leaks);
        System.out.println("Takeaway: the table is hand-built. The tool checks citations, coverage and leaks, not truth.");
        // Exit 1 on any reference error, coverage gap or leak. NOT-IN-SOURCE verdicts are findings, not failures.
        System.exit(errors + gaps + leaks == 0 ? 0 : 1);
    }

    /** Every summary bullet must be fully covered by claim texts, and every claim must be in the summary. */
    static int coverage(String name, List<String> summaryLines, List<List<String>> rows) {
        List<String> claims = new ArrayList<>();
        for (List<String> row : rows) {
            if (row.size() >= 2) {
                claims.add(row.get(1));
            }
        }
        List<String> bullets = new ArrayList<>();
        for (String line : summaryLines) {
            String t = line.strip();
            if (t.matches("([-*]|\\d+\\.)\\s+.*")) {
                bullets.add(t.replaceFirst("^([-*]|\\d+\\.)\\s+", ""));
            }
        }
        if (bullets.isEmpty()) { // prose summary: use every non-heading line
            for (String line : summaryLines) {
                if (!line.isBlank() && !line.strip().startsWith("#")) {
                    bullets.add(line.strip());
                }
            }
        }
        System.out.println("--- Coverage: every sentence of " + name + " needs a claim (" + bullets.size() + " bullets) ---");
        int gaps = 0;
        List<String> keys = new ArrayList<>();
        for (String c : claims) {
            keys.add(trimEnd(norm(c)));
        }
        List<String> byLength = new ArrayList<>(keys);
        byLength.sort((a, b) -> b.length() - a.length());
        String all = norm(String.join(" ", bullets));
        for (int i = 0; i < keys.size(); i++) {
            if (!keys.get(i).isEmpty() && !all.contains(keys.get(i))) {
                gaps++;
                System.out.println("ORPHAN    claim text is not in the summary: " + claims.get(i));
            }
        }
        for (String bullet : bullets) {
            String rest = norm(bullet);
            for (String k : byLength) {
                if (!k.isEmpty()) {
                    rest = rest.replace(k, " ");
                }
            }
            List<String> words = new ArrayList<>();
            for (String w : rest.split("[\\s,;:.!?()]+")) {
                if (!w.isEmpty() && !List.of("and", "but", "also", "then").contains(w)) {
                    words.add(w);
                }
            }
            String left = String.join(" ", words);
            if (!left.isEmpty()) {
                gaps++;
                System.out.println("UNCOVERED no claim covers: \"" + left + "\"   in: " + bullet);
            }
        }
        if (gaps == 0) {
            System.out.println("every summary sentence has a claim, and every claim is in the summary");
        }
        return gaps;
    }

    static String trimEnd(String s) {
        return s.replaceAll("[\\s.,;:!?]+$", "");
    }

    static String verify(List<String> source, String lines, String evidence, String verdict) {
        switch (verdict) {
            case "not-found":
                return lines.equals("none") ? null : "a not-found claim must use 'none' as its line";
            case "supported":
            case "partly":
                break;
            default:
                return "verdict must be supported, partly or not-found, got '" + verdict + "'";
        }
        if (!lines.matches("\\d+(-\\d+)?")) {
            return "line reference must look like 12 or 12-14, got '" + lines + "'";
        }
        String[] parts = lines.split("-");
        int from = Integer.parseInt(parts[0]);
        int to = parts.length == 2 ? Integer.parseInt(parts[1]) : from;
        if (from < 1 || to < from || to > source.size()) {
            return "line " + lines + " does not exist (source has " + source.size() + " lines)";
        }
        String text = norm(String.join(" ", source.subList(from - 1, to)));
        if (!text.contains(norm(evidence))) {
            return "evidence '" + evidence + "' is not on line " + lines;
        }
        return null;
    }

    static String norm(String s) {
        return s.replaceAll("[`\"]", "").replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT);
    }

    static List<List<String>> tableRows(List<String> file) {
        List<List<String>> rows = new ArrayList<>();
        boolean header = true;
        for (String line : file) {
            String t = line.strip();
            if (!t.startsWith("|")) {
                continue;
            }
            if (header) {
                header = false;
                continue;
            }
            if (t.matches("[|:\\- ]+")) {
                continue;
            }
            List<String> cells = new ArrayList<>();
            for (String c : t.substring(1, t.endsWith("|") ? t.length() - 1 : t.length()).split("\\|", -1)) {
                cells.add(c.strip());
            }
            rows.add(cells);
        }
        return rows;
    }
}
