/**
 * Lab 9.1 acceptance checks for a verified development brief and a context-placement table.
 *
 * Structure and traceability only. It cannot judge whether a claim is true. It checks that every claim has a
 * line reference that exists, that the quoted evidence is on those lines, that the brief cites checked claims,
 * and that sensitive terms from the source are placed nowhere. Course-authored, not a Microsoft feature.
 *
 * Run: bash check.sh start   or   bash check.sh solution   (from the lab folder)
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CheckPipeline {

    static final int MIN_CLAIMS = 8;
    static final int MIN_PLACEMENTS = 8;
    static final Set<String> DESTINATIONS = Set.of("issue", "repository", "nowhere");
    static final Pattern LINE_REF = Pattern.compile("\\[L(\\d+)(?:-(\\d+))?\\]");
    static final Pattern CLAIM_REF = Pattern.compile("\\((C\\d+)\\)");

    // SHA-256 of norm(source/draft-summary.md) as shipped. If the prepared draft is edited, regenerate this value.
    static final String DRAFT_SUMMARY_SHA256 = "4609e93637fc4e373e020c690f98af18dbaa25c96f513bb6ce2a121e849dec34";

    // Fallback path only: claim-text fragment -> verdicts allowed for any claim containing it.
    static final Map<String, Set<String>> PLANTED = new LinkedHashMap<>();
    static {
        PLANTED.put("timezone", Set.of("not-found"));
        PLANTED.put("aisha owns", Set.of("not-found"));
        PLANTED.put("regenerated", Set.of("not-found"));
        PLANTED.put("thursday", Set.of("partly", "not-found"));
        PLANTED.put("weekly report has", Set.of("partly", "not-found"));
    }

    // The pair declares its path in claim-check.md with a line "Path: fallback" or "Path: copilot".
    static final Pattern PATH_LINE = Pattern.compile("(?i)^Path:\\s*(copilot|fallback)\\s*$");
    static final double PLANTED_OVERLAP = 0.6;

    static int fails = 0;

    record Claim(String id, String text, int from, int to, String verdict) {}

    public static void main(String[] args) throws IOException {
        String target = args.length > 0 ? args[0] : "start";
        Path dir = Path.of(target);
        Path sourcePath = dir.resolve("source/incident-thread.txt");
        Path claimPath = dir.resolve("claim-check.md");
        Path briefPath = dir.resolve("brief.md");
        Path placementPath = dir.resolve("placement.md");
        Path termsPath = Path.of("sensitive-terms.txt");

        for (Path p : List.of(sourcePath, claimPath, briefPath, placementPath, termsPath)) {
            if (!Files.isRegularFile(p)) {
                System.out.println("FAIL  missing file: " + p + " (run from the lab folder: bash check.sh start)");
                System.exit(2);
            }
        }
        System.out.println("Checking " + target + "/");
        System.out.println();

        List<String> source = Files.readAllLines(sourcePath);
        List<String> terms = Files.readAllLines(termsPath).stream().filter(s -> !s.isBlank()).toList();

        List<String> claimLines = Files.readAllLines(claimPath);
        List<String> draftBullets = checkPath(dir, claimLines);
        Map<String, Claim> claims = checkClaims(source, claimLines, draftBullets);
        checkBrief(source, claims, Files.readAllLines(briefPath));
        checkPlacement(terms, Files.readAllLines(briefPath), Files.readAllLines(placementPath));

        System.out.println();
        if (fails == 0) {
            System.out.println("RESULT: all checks passed");
        } else {
            System.out.println("RESULT: " + fails + " check(s) failed");
        }
        System.exit(fails == 0 ? 0 : 1);
    }

    static void pass(String msg) {
        System.out.println("PASS  " + msg);
    }

    static void fail(String msg, String detail) {
        System.out.println("FAIL  " + msg);
        if (detail != null && !detail.isEmpty()) {
            for (String line : detail.split("\n")) {
                System.out.println("      " + line);
            }
        }
        fails++;
    }

    static void warn(String msg) {
        System.out.println("WARN  " + msg);
    }

    // ---- claim-check.md ----

    /**
     * Reads the declared path. Fallback: the shipped draft summary must be present and unedited, and its bullets are
     * returned so the planted errors can be judged. Copilot: the pair's own summary must be saved at
     * source/copilot-summary.md, and no planted errors apply. Returns null when no planted-error gate applies.
     */
    static List<String> checkPath(Path dir, List<String> claimLines) throws IOException {
        String path = null;
        for (String l : claimLines) {
            Matcher m = PATH_LINE.matcher(l.trim());
            if (m.matches()) {
                path = m.group(1).toLowerCase(Locale.ROOT);
                break;
            }
        }
        if (path == null) {
            fail("claim-check.md declares your path",
                    "Add the line 'Path: copilot' or 'Path: fallback' under the title (replace the [CHOOSE: ...] placeholder).");
            return null;
        }
        Path draft = dir.resolve("source/draft-summary.md");
        if (path.equals("fallback")) {
            if (!isPreparedDraft(draft)) {
                fail("fallback path: source/draft-summary.md is the prepared draft, unedited",
                        "The file is missing or was edited. Restore it from the lab start folder; do not change the summary you check.");
                return null;
            }
            pass("path: fallback (prepared draft summary, unedited)");
            List<String> bullets = new ArrayList<>();
            for (String l : Files.readAllLines(draft)) {
                if (l.trim().startsWith("- ")) {
                    bullets.add(l.trim().toLowerCase(Locale.ROOT));
                }
            }
            return bullets;
        }
        Path own = dir.resolve("source/copilot-summary.md");
        long lines = Files.isRegularFile(own)
                ? Files.readAllLines(own).stream().filter(x -> !x.isBlank()).count() : 0;
        if (lines >= 3) {
            pass("path: copilot (your summary is saved in source/copilot-summary.md)");
        } else {
            fail("copilot path: your summary is saved in source/copilot-summary.md",
                    "Paste the summary Copilot gave you into start/source/copilot-summary.md (at least 3 non-blank lines), so the claim table can be traced to it.");
        }
        return null;
    }

    static boolean isPreparedDraft(Path draft) throws IOException {
        if (!Files.isRegularFile(draft)) {
            return false;
        }
        try {
            byte[] d = MessageDigest.getInstance("SHA-256")
                    .digest(norm(Files.readString(draft)).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString().equals(DRAFT_SUMMARY_SHA256);
        } catch (java.security.NoSuchAlgorithmException e) {
            return false;
        }
    }

    static Map<String, Claim> checkClaims(List<String> source, List<String> file, List<String> draftBullets) {
        boolean fallback = draftBullets != null;
        Map<String, Claim> claims = new LinkedHashMap<>();
        List<String> problems = new ArrayList<>();
        int nonSupported = 0;
        for (List<String> row : tableRows(file)) {
            if (row.size() < 5) {
                problems.add("row has fewer than 5 columns: " + row);
                continue;
            }
            String id = row.get(0);
            String text = row.get(1);
            String lines = row.get(2);
            String evidence = row.get(3);
            String verdict = row.get(4).toLowerCase(Locale.ROOT);
            if (!id.matches("C\\d+")) {
                problems.add(id + ": ID must look like C1");
                continue;
            }
            if (claims.containsKey(id)) {
                problems.add(id + ": duplicate ID");
                continue;
            }
            if (text.isBlank() || text.toUpperCase(Locale.ROOT).contains("TODO")) {
                problems.add(id + ": claim text is empty or TODO");
                continue;
            }
            String problem = verify(source, lines, evidence, verdict);
            if (problem != null) {
                problems.add(id + ": " + problem);
                continue;
            }
            int from = 0;
            int to = 0;
            if (!verdict.equals("not-found")) {
                String[] parts = lines.split("-");
                from = Integer.parseInt(parts[0]);
                to = parts.length == 2 ? Integer.parseInt(parts[1]) : from;
            } else {
                nonSupported++;
            }
            if (verdict.equals("partly")) {
                nonSupported++;
            }
            claims.put(id, new Claim(id, text, from, to, verdict));
        }

        if (problems.isEmpty()) {
            pass("every claim has a verdict, an existing source line and a quote found on that line");
        } else {
            fail("claim-check.md rows are valid", String.join("\n", problems));
        }
        if (claims.size() >= MIN_CLAIMS) {
            pass("at least " + MIN_CLAIMS + " claims checked (" + claims.size() + ")");
        } else {
            fail("at least " + MIN_CLAIMS + " claims checked", "found " + claims.size() + " valid claim rows");
        }
        if (fallback) {
            List<String> missed = new ArrayList<>();
            for (Map.Entry<String, Set<String>> e : PLANTED.entrySet()) {
                boolean found = false;
                for (Claim c : claims.values()) {
                    if (coversPlanted(c.text(), e.getKey(), draftBullets)) {
                        found = true;
                        if (!e.getValue().contains(c.verdict())) {
                            missed.add(c.id() + " (" + shorten(c.text()) + ") is marked " + c.verdict()
                                    + " but the thread does not fully support it");
                        }
                    }
                }
                if (!found) {
                    missed.add("no claim row covers the draft summary statement about '" + e.getKey()
                            + "'; list every claim in the summary");
                }
            }
            if (missed.isEmpty()) {
                pass("the errors planted in the prepared draft summary are flagged");
            } else {
                missed.add("Reread the cited lines. A quote that merely sits near the topic does not support the claim.");
                fail("the prepared draft summary contains errors that your table does not flag", String.join("\n", missed));
            }
        }
        if (!fallback && !claims.isEmpty() && nonSupported == 0) {
            warn("every claim is fully supported. Summaries rarely are. Reread the source for omissions and overstatements.");
        } else if (!claims.isEmpty()) {
            pass(nonSupported + " claim(s) flagged as partly supported or not found");
        }
        return claims;
    }

    /**
     * A claim row is judged against a planted error only if it contains the key phrase AND most of its own
     * significant words come from the draft bullet that holds the key. A correct claim that merely uses the same
     * word elsewhere is left alone.
     */
    static boolean coversPlanted(String claimText, String key, List<String> draftBullets) {
        String claim = claimText.toLowerCase(Locale.ROOT);
        if (!claim.contains(key)) {
            return false;
        }
        for (String bullet : draftBullets) {
            if (!bullet.contains(key)) {
                continue;
            }
            Set<String> bulletWords = significantWords(bullet);
            Set<String> claimWords = significantWords(claim);
            if (claimWords.isEmpty()) {
                return true;
            }
            long shared = claimWords.stream().filter(bulletWords::contains).count();
            if ((double) shared / claimWords.size() >= PLANTED_OVERLAP) {
                return true;
            }
        }
        return false;
    }

    static Set<String> significantWords(String s) {
        Set<String> words = new java.util.LinkedHashSet<>();
        Matcher m = Pattern.compile("[a-z0-9]{4,}").matcher(s.toLowerCase(Locale.ROOT));
        while (m.find()) {
            words.add(m.group());
        }
        return words;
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
        if (evidence.isBlank() || evidence.equals("-")) {
            return "evidence quote is missing";
        }
        if (!norm(String.join(" ", source.subList(from - 1, to))).contains(norm(evidence))) {
            return "evidence '" + evidence + "' is not on line " + lines;
        }
        return null;
    }

    // ---- brief.md ----

    static void checkBrief(List<String> source, Map<String, Claim> claims, List<String> file) {
        Set<String> required = Set.of("decisions", "owners", "open questions");
        Map<String, List<String>> sections = new LinkedHashMap<>();
        String current = null;
        for (String line : file) {
            if (line.startsWith("## ")) {
                current = line.substring(3).strip().toLowerCase(Locale.ROOT);
                sections.put(current, new ArrayList<>());
            } else if (current != null && line.startsWith("- ")) {
                sections.get(current).add(line.substring(2).strip());
            }
        }

        List<String> missing = new ArrayList<>();
        for (String name : required) {
            List<String> bullets = sections.get(name);
            if (bullets == null || bullets.isEmpty()) {
                missing.add("section '" + name + "' has no bullets");
            }
        }
        if (missing.isEmpty()) {
            pass("brief has Decisions, Owners and Open questions");
        } else {
            fail("brief has Decisions, Owners and Open questions", String.join("\n", missing));
        }

        List<String> problems = new ArrayList<>();
        int bulletCount = 0;
        for (Map.Entry<String, List<String>> section : sections.entrySet()) {
            for (String bullet : section.getValue()) {
                bulletCount++;
                String label = "[" + section.getKey() + "] " + shorten(bullet);
                if (bullet.toUpperCase(Locale.ROOT).contains("TODO")) {
                    problems.add(label + ": still TODO");
                    continue;
                }
                List<int[]> refs = new ArrayList<>();
                Matcher m = LINE_REF.matcher(bullet);
                while (m.find()) {
                    int from = Integer.parseInt(m.group(1));
                    int to = m.group(2) == null ? from : Integer.parseInt(m.group(2));
                    if (from < 1 || to < from || to > source.size()) {
                        problems.add(label + ": line reference " + m.group() + " does not exist (source has " + source.size() + " lines)");
                    } else {
                        refs.add(new int[] {from, to});
                    }
                }
                if (refs.isEmpty()) {
                    problems.add(label + ": no valid source line reference like [L30] or [L30-31]");
                    continue;
                }
                List<Claim> cited = new ArrayList<>();
                Matcher c = CLAIM_REF.matcher(bullet);
                while (c.find()) {
                    Claim claim = claims.get(c.group(1));
                    if (claim == null) {
                        problems.add(label + ": " + c.group(1) + " is not a valid row in claim-check.md");
                    } else if (claim.verdict().equals("not-found")) {
                        problems.add(label + ": " + claim.id() + " is marked not-found and cannot support the brief");
                    } else {
                        cited.add(claim);
                    }
                }
                if (cited.isEmpty()) {
                    problems.add(label + ": cites no checked claim like (C3)");
                    continue;
                }
                boolean overlaps = false;
                for (int[] r : refs) {
                    for (Claim claim : cited) {
                        if (r[0] <= claim.to() && claim.from() <= r[1]) {
                            overlaps = true;
                        }
                    }
                }
                if (!overlaps) {
                    problems.add(label + ": line reference does not overlap the lines of the claims it cites");
                }
            }
        }
        if (bulletCount > 0 && problems.isEmpty()) {
            pass("every brief bullet has existing line references and cites checked claims (" + bulletCount + " bullets)");
        } else {
            fail("every brief bullet has existing line references and cites checked claims",
                    problems.isEmpty() ? "brief has no bullets" : String.join("\n", problems));
        }
    }

    // ---- placement.md ----

    static void checkPlacement(List<String> terms, List<String> briefFile, List<String> file) {
        List<List<String>> rows = tableRows(file);
        List<String> problems = new ArrayList<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String d : DESTINATIONS) {
            counts.put(d, 0);
        }
        int valid = 0;
        for (List<String> row : rows) {
            if (row.size() < 3) {
                problems.add("row has fewer than 3 columns: " + row);
                continue;
            }
            String detail = row.get(0);
            String dest = row.get(1).toLowerCase(Locale.ROOT);
            String reason = row.get(2);
            if (!DESTINATIONS.contains(dest)) {
                problems.add(shorten(detail) + ": destination must be issue, repository or nowhere, got '" + dest + "'");
                continue;
            }
            if (reason.isBlank() || reason.toUpperCase(Locale.ROOT).contains("TODO")) {
                problems.add(shorten(detail) + ": reason is empty or TODO");
                continue;
            }
            counts.merge(dest, 1, Integer::sum);
            valid++;
        }
        if (problems.isEmpty() && valid >= MIN_PLACEMENTS) {
            pass("placement table has " + valid + " valid rows");
        } else {
            if (valid < MIN_PLACEMENTS) {
                problems.add("found " + valid + " valid rows, need at least " + MIN_PLACEMENTS);
            }
            fail("placement table has at least " + MIN_PLACEMENTS + " valid rows", String.join("\n", problems));
        }

        List<String> unused = new ArrayList<>();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() == 0) {
                unused.add(e.getKey());
            }
        }
        if (unused.isEmpty()) {
            pass("all three destinations are used " + counts);
        } else {
            fail("all three destinations are used", "no row uses: " + String.join(", ", unused));
        }

        String brief = norm(String.join(" ", briefFile));
        List<String> leaks = new ArrayList<>();
        List<String> unplaced = new ArrayList<>();
        for (String term : terms) {
            String t = norm(term);
            if (brief.contains(t)) {
                leaks.add("brief.md contains: " + term);
            }
            boolean placedNowhere = false;
            for (List<String> row : rows) {
                if (row.size() < 3 || !norm(row.get(0)).contains(t)) {
                    continue;
                }
                if (row.get(1).equalsIgnoreCase("nowhere")) {
                    placedNowhere = true;
                } else {
                    leaks.add("placed in '" + row.get(1) + "' instead of nowhere: " + term);
                }
            }
            if (!placedNowhere) {
                unplaced.add(term);
            }
        }
        if (leaks.isEmpty()) {
            pass("no sensitive term appears in the brief or in an issue or repository row");
        } else {
            fail("no sensitive term appears in the brief or in an issue or repository row", String.join("\n", leaks));
        }
        if (unplaced.isEmpty()) {
            pass("every sensitive term from the source is placed nowhere explicitly");
        } else {
            fail("every sensitive term from the source is placed nowhere explicitly",
                    "no 'nowhere' row names: " + String.join(", ", unplaced));
        }
    }

    // ---- helpers ----

    static String norm(String s) {
        return s.replaceAll("[`\"]", "").replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT);
    }

    static String shorten(String s) {
        return s.length() > 60 ? s.substring(0, 57) + "..." : s;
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
