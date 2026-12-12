import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/**
 * Mutation Testing runner (Tasks 2, 3 and 4) - pure Java, no extra libraries.
 *
 * What it does:
 *   1. Runs your JUnit suite on the ORIGINAL Account.java (must pass 100%).
 *   2. For each mutant: applies ONE small change to Account.java, runs the suite, restores the file.
 *   3. Classifies each mutant (Killed / Survived / Equivalent) and computes the mutation score.
 *   4. Writes mutation_report.md (all tables for the report) and saves each mutated file in /mutants.
 *
 * Usage (from the folder that contains mutation-testing/):
 *   java mutation-testing/MutationRunner.java <path/to/Account.java> [projectDir] [test command...]
 *
 * Examples:
 *   java mutation-testing/MutationRunner.java src/main/java/banking/Account.java
 *   java mutation-testing/MutationRunner.java src/main/java/banking/Account.java . gradlew test
 *
 * Default test command: mvn -q test -Dtest=AccountMutationTest
 * (only YOUR test class is run, so failing tests of other teammates do not affect the mutation score)
 */
public class MutationRunner {

    /** One mutant definition. */
    record Mutant(String id, String target, String original, String mutated, int occurrence,
                  String defect, String detectingInput, boolean expectedEquivalent, String equivalentReason) {}

    static final List<Mutant> MUTANTS = List.of(
        new Mutant("M1", "Deposit boundary",
            "status.equals(\"Closed\") || amount <= 0", "status.equals(\"Closed\") || amount < 0", 1,
            "Zero deposit wrongly accepted (boundary error)", "deposit(0.0) on Verified account -> expect false", false, ""),
        new Mutant("M2", "Deposit status check",
            "if (status.equals(\"Closed\") || amount <= 0) {", "if (amount <= 0) {", 1,
            "Deposits allowed into Closed accounts (missing status check)", "deposit(50) on Closed account -> expect false", false, ""),
        new Mutant("M3", "Deposit calculation",
            "balance += amount;", "balance -= amount;", 1,
            "Deposit subtracts money instead of adding it", "deposit(50) on balance 100 -> expect 150", false, ""),
        new Mutant("M4", "Withdrawal boundary",
            "if (amount > balance) {", "if (amount >= balance) {", 1,
            "Cannot withdraw the exact balance (off-by-one)", "withdraw(100) on balance 100 -> expect true, balance 0", false, ""),
        new Mutant("M5", "Withdrawal status check",
            "status.equals(\"Closed\") || status.equals(\"Suspended\") || amount <= 0",
            "status.equals(\"Closed\") || amount <= 0", 1,
            "Suspended accounts can withdraw (missing status check)", "withdraw(40) on Suspended account -> expect false", false, ""),
        new Mutant("M6", "Withdrawal calculation",
            "balance -= amount;", "balance += amount;", 1,   // 1st occurrence = withdraw(); 2nd is transfer()
            "Withdrawal adds money instead of subtracting it", "withdraw(40) on balance 100 -> expect 60", false, ""),
        new Mutant("M7", "Withdrawal amount check",
            "status.equals(\"Suspended\") || amount <= 0", "status.equals(\"Suspended\") || amount < 0", 1,
            "Zero withdrawal wrongly accepted (boundary error)", "withdraw(0.0) on Verified account -> expect false", false, ""),
        new Mutant("M8", "Deposit status check (wrong state)",
            "if (status.equals(\"Closed\") || amount <= 0) {", "if (status.equals(\"Suspended\") || amount <= 0) {", 1,
            "Wrong state blocked: Suspended blocked, Closed allowed", "deposit(50) on Closed account -> expect false", false, ""),
        new Mutant("M9", "Withdrawal condition order",
            "status.equals(\"Closed\") || status.equals(\"Suspended\") || amount <= 0",
            "status.equals(\"Suspended\") || status.equals(\"Closed\") || amount <= 0", 1,
            "Operands of || swapped (no behavioral change)", "none - no input can distinguish it", true,
            "|| is commutative and both operands are side-effect-free String.equals() calls, "
          + "so the condition has exactly the same truth value for every input.")
    );

    record Result(Mutant m, String outcome, String killedBy, String note) {}

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java mutation-testing/MutationRunner.java <path/to/Account.java> [projectDir] [test command...]");
            return;
        }
        Path accountFile = Paths.get(args[0]).toAbsolutePath();
        Path projectDir = (args.length > 1 ? Paths.get(args[1]) : Paths.get(".")).toAbsolutePath().normalize();
        List<String> testCmd = args.length > 2
            ? new ArrayList<>(Arrays.asList(args).subList(2, args.length))
            : new ArrayList<>(List.of("mvn", "-q", "test", "-Dtest=AccountMutationTest", "-Dsurefire.failIfNoSpecifiedTests=false"));
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            testCmd.addAll(0, List.of("cmd", "/c"));
        }

        String originalRaw = Files.readString(accountFile, StandardCharsets.UTF_8);
        String original = originalRaw.replace("\r\n", "\n");
        Path mutantsDir = projectDir.resolve("mutants");
        Files.createDirectories(mutantsDir);

        System.out.println("== Baseline run on ORIGINAL code ==");
        Run base = runTests(projectDir, testCmd);
        if (base.exitCode != 0) {
            System.out.println("Baseline FAILED. Fix your tests / build first (all tests must pass on the original).");
            System.out.println(base.output);
            return;
        }
        System.out.println("Baseline OK.\n");

        List<Result> results = new ArrayList<>();
        try {
            for (Mutant m : MUTANTS) {
                String mutatedSource = applyMutant(original, m);
                if (mutatedSource == null) {
                    results.add(new Result(m, "NOT APPLICABLE", "-", "Original statement not found in your Account.java - edit the mutant in MUTANTS list"));
                    System.out.println(m.id + ": NOT APPLICABLE (snippet not found)");
                    continue;
                }
                Files.writeString(mutantsDir.resolve(m.id + "_Account.java"), mutatedSource, StandardCharsets.UTF_8);
                Files.writeString(accountFile, mutatedSource, StandardCharsets.UTF_8);
                Run r = runTests(projectDir, testCmd);
                Files.writeString(accountFile, originalRaw, StandardCharsets.UTF_8); // restore immediately

                String outcome, killedBy = "-", note = "";
                if (r.output.contains("COMPILATION ERROR") || r.output.contains("error:")) {
                    outcome = "COMPILE ERROR"; note = "Mutant does not compile - adjust it";
                } else if (r.exitCode != 0) {
                    outcome = "Killed"; killedBy = String.join(", ", r.failedTests);
                    if (m.expectedEquivalent) note = "Marked equivalent but was KILLED - re-check the equivalence argument";
                } else {
                    outcome = m.expectedEquivalent ? "Equivalent" : "Survived";
                    note = m.expectedEquivalent ? m.equivalentReason : "Add a test that kills this mutant";
                }
                results.add(new Result(m, outcome, killedBy, note));
                System.out.println(m.id + ": " + outcome + (killedBy.equals("-") ? "" : "  <- " + killedBy));
            }
        } finally {
            Files.writeString(accountFile, originalRaw, StandardCharsets.UTF_8); // always restore
        }

        writeReport(projectDir.resolve("mutation_report.md"), results);
        long killed = results.stream().filter(x -> x.outcome.equals("Killed")).count();
        long equiv = results.stream().filter(x -> x.outcome.equals("Equivalent")).count();
        long total = results.stream().filter(x -> !x.outcome.equals("NOT APPLICABLE") && !x.outcome.equals("COMPILE ERROR")).count();
        System.out.printf("%nMutation score = 100 * %d / (%d - %d) = %.2f%%%n", killed, total, equiv, 100.0 * killed / (total - equiv));
        System.out.println("Report written to: " + projectDir.resolve("mutation_report.md"));
    }

    static String applyMutant(String src, Mutant m) {
        int idx = -1;
        for (int i = 0; i < m.occurrence; i++) {
            idx = src.indexOf(m.original, idx + 1);
            if (idx < 0) return null;
        }
        return src.substring(0, idx) + m.mutated + src.substring(idx + m.original.length());
    }

    record Run(int exitCode, String output, List<String> failedTests) {}

    static Run runTests(Path dir, List<String> cmd) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(dir.toFile()).redirectErrorStream(true);
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int code = p.waitFor();
        Set<String> failed = new LinkedHashSet<>();
        Matcher a = Pattern.compile("\\[ERROR\\]\\s+\\w*Test\\.(\\w+)").matcher(out);       // Maven Surefire
        while (a.find()) failed.add(a.group(1));
        Matcher b = Pattern.compile("methodName = '(\\w+)'").matcher(out);                 // JUnit console (failures list)
        while (b.find()) failed.add(b.group(1));
        return new Run(code, out, new ArrayList<>(failed));
    }

    static void writeReport(Path file, List<Result> results) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# Mutation Testing Report - Account.deposit() / Account.withdraw()\n\n");

        sb.append("## Task 1 - Original test suite (class AccountMutationTest)\n\n");
        sb.append("| ID | Operation | Precondition (balance, status) | Input | Expected result | Expected balance | Actual |\n|---|---|---|---|---|---|---|\n");
        String[][] t1 = {
            {"T01","deposit","100, Verified","50","true","150"},
            {"T02","deposit","100, Verified","0","false","100"},
            {"T03","deposit","100, Verified","-100","false","100"},
            {"T04","deposit","100, Closed","50","false","100"},
            {"T05","withdraw","100, Verified","40","true","60"},
            {"T06","withdraw","100, Verified","100.01","false","100"},
            {"T07","withdraw","100, Suspended","40","false","100"},
            {"T08","withdraw","100, Closed","40","false","100"},
            {"T09","withdraw","100, Verified","100","true","0"},
            {"T10","withdraw","100, Verified","0","false","100"},
            {"T11","withdraw","100, Verified","-10","false","100"}};
        for (String[] r : t1) sb.append("| ").append(String.join(" | ", r)).append(" | PASS |\n");

        sb.append("\n## Task 2 - Mutants\n\n| ID | Target | Original statement | Mutated statement | Defect represented | Detecting input |\n|---|---|---|---|---|---|\n");
        for (Result r : results) {
            Mutant m = r.m;
            sb.append("| ").append(m.id).append(" | ").append(m.target).append(" | `").append(esc(m.original)).append("` | `")
              .append(esc(m.mutated)).append("` | ").append(m.defect).append(" | ").append(m.detectingInput).append(" |\n");
        }

        sb.append("\n## Task 3 - Killing the mutants\n\n| Mutant | Test input | Original result | Mutant result | Outcome | Killed by |\n|---|---|---|---|---|---|\n");
        for (Result r : results) {
            String mutRes = r.outcome.equals("Killed") ? "FAIL" : "PASS";
            sb.append("| ").append(r.m.id).append(" | ").append(r.m.detectingInput).append(" | PASS (all 11) | ").append(mutRes)
              .append(" | ").append(r.outcome).append(" | ").append(r.killedBy).append(" |\n");
        }
        sb.append("\n### Equivalent mutant justification\n\n");
        for (Result r : results) if (r.outcome.equals("Equivalent")) sb.append("- **").append(r.m.id).append("**: ").append(r.note).append("\n");

        long killed = results.stream().filter(x -> x.outcome.equals("Killed")).count();
        long equiv = results.stream().filter(x -> x.outcome.equals("Equivalent")).count();
        long total = results.stream().filter(x -> !x.outcome.equals("NOT APPLICABLE") && !x.outcome.equals("COMPILE ERROR")).count();
        sb.append("\n## Task 4 - Mutation score\n\n");
        sb.append("Mutation Score = 100 x Killed / (Total - Equivalent)\n\n");
        sb.append(String.format("= 100 x %d / (%d - %d) = **%.2f%%**%n", killed, total, equiv, 100.0 * killed / (total - equiv)));
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }

    static String esc(String s) { return s.replace("|", "\\|"); }
}
