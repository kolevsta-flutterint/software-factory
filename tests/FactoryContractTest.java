import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class FactoryContractTest {
    private record Stage(String name, String skill, String report) {}

    private static final List<Stage> STAGES = List.of(
            new Stage("research", "core-research", "research.md"),
            new Stage("architecture", "software-architect-advanced", "architecture.md"),
            new Stage("planning", "task-planner", "plan.md"),
            new Stage("development", "software-developer", "development.md"),
            new Stage("security", "security-engineer", "security.md"),
            new Stage("qa", "senior-qa", "qa.md"),
            new Stage("review", "pr-review", "review.md"),
            new Stage("simplify", "simplify", "simplify.md"),
            new Stage("final-verification", "ship", "final-verification.md"),
            new Stage("ship", "ship", "handoff.md"));

    private static final Pattern SKILL_NAME = Pattern.compile("[a-z0-9]+(?:-[a-z0-9]+)*");

    public static void main(String[] args) throws IOException {
        Map<String, String> files = loadFiles();
        expectValid(files);

        expectInvalid(files, "skill metadata", "skill:core-research",
                files.get("skill:core-research").replace("name: core-research", "name: wrong-name"));
        expectInvalid(files, "missing skill", "skill:senior-qa", null);
        expectInvalid(files, "developer copy drift", "developer-copy",
                files.get("developer-copy") + "\nchanged");
        expectInvalid(files, "out-of-order stages", "coordinator",
                files.get("coordinator").replace("| research | `core-research` |",
                        "| research | `task-planner` |"));
        expectInvalid(files, "missing task stage", "task-template",
                files.get("task-template").replace("| qa | pending | qa.md |", ""));
        expectInvalid(files, "missing stage report", "skill:ship",
                files.get("skill:ship").replace("`handoff.md`", "`other.md`"));
        expectInvalid(files, "missing simple architect skill", "skill:software-architect-simple", null);
        expectInvalid(files, "missing simple architect handoff", "skill:software-architect-advanced",
                files.get("skill:software-architect-advanced")
                        .replace("`software-architect-simple`", "`other`"));
        expectInvalid(files, "missing advanced architect handoff", "skill:software-architect-simple",
                files.get("skill:software-architect-simple")
                        .replace("`software-architect-advanced`", "`other`"));
        expectInvalid(files, "missing factory architecture fallback", "coordinator",
                files.get("coordinator").replace("Then use `software-architect-simple`", "Skip fallback"));
        expectInvalid(files, "missing factory architecture blocker", "coordinator",
                files.get("coordinator").replace("Mark the architecture stage blocked in `task.md`",
                        "Continue without blocking"));
        System.out.println("Factory contract checks passed (including 11 negative cases).");
    }

    private static Map<String, String> loadFiles() throws IOException {
        Map<String, String> files = new LinkedHashMap<>();
        files.put("coordinator", read(Path.of(".claude", "skills", "factory", "SKILL.md")));
        files.put("developer-copy", read(Path.of(".github", "skills", "software-developer", "SKILL.md")));
        files.put("task-template", read(Path.of("docs", "factory", "templates", "task.md")));
        files.put("report-template", read(Path.of("docs", "factory", "templates", "stage-report.md")));
        files.put("workflow", read(Path.of("docs", "factory", "workflow.md")));
        files.put("skill:software-architect-simple",
                read(Path.of(".claude", "skills", "software-architect-simple", "SKILL.md")));
        for (Stage stage : STAGES) {
            String key = "skill:" + stage.skill();
            if (!files.containsKey(key)) {
                files.put(key, read(Path.of(".claude", "skills", stage.skill(), "SKILL.md")));
            }
        }
        return files;
    }

    private static String read(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static List<String> validate(Map<String, String> files) {
        List<String> errors = new ArrayList<>();
        checkSkill(errors, "factory", files.get("coordinator"));
        for (Stage stage : STAGES) {
            checkSkill(errors, stage.skill(), files.get("skill:" + stage.skill()));
        }
        checkSkill(errors, "software-architect-simple", files.get("skill:software-architect-simple"));
        String simpleArchitect = files.getOrDefault("skill:software-architect-simple", "");
        String advancedArchitect = files.getOrDefault("skill:software-architect-advanced", "");
        if (!simpleArchitect.contains("`software-architect-advanced`")) {
            errors.add("Simple architect skill does not refer to advanced architect skill.");
        }
        if (!advancedArchitect.contains("`software-architect-simple`")) {
            errors.add("Advanced architect skill does not refer to simple architect skill.");
        }
        String developer = files.get("skill:software-developer");
        if (developer == null || !developer.equals(files.get("developer-copy"))) {
            errors.add("Developer skill copies differ.");
        }

        String coordinator = files.getOrDefault("coordinator", "");
        String task = files.getOrDefault("task-template", "");
        String workflow = files.getOrDefault("workflow", "");
        int architectureFallback = checkOrdered(errors, coordinator, -1,
                "When architecture is needed, start with `software-architect-advanced`", "coordinator");
        architectureFallback = checkOrdered(errors, coordinator, architectureFallback,
                "exploration and information gathering in `architecture.md`", "coordinator");
        architectureFallback = checkOrdered(errors, coordinator, architectureFallback,
                "Then use `software-architect-simple`", "coordinator");
        checkOrdered(errors, coordinator, architectureFallback,
                "Mark the architecture stage blocked in `task.md`", "coordinator");
        int coordinatorPosition = -1;
        int taskPosition = -1;
        int workflowPosition = -1;
        for (Stage stage : STAGES) {
            coordinatorPosition = checkOrdered(errors, coordinator, coordinatorPosition,
                    "| " + stage.name() + " | `" + stage.skill() + "` |", "coordinator");
            taskPosition = checkOrdered(errors, task, taskPosition,
                    "| " + stage.name() + " | pending | " + stage.report() + " |", "task template");
            workflowPosition = checkOrdered(errors, workflow, workflowPosition,
                    "| " + stage.name() + " | `" + stage.skill() + "` | `" + stage.report() + "` |",
                    "workflow");
            String skill = files.get("skill:" + stage.skill());
            if (skill == null || !skill.contains("`" + stage.report() + "`")) {
                errors.add(stage.skill() + " does not name report " + stage.report() + ".");
            }
        }
        String report = files.getOrDefault("report-template", "");
        for (String section : List.of("Scope and inputs", "Candidate identity", "Evidence and checks",
                "Findings, risks and disposition", "Handoff and approvals")) {
            if (!report.contains(section)) {
                errors.add("Report template is missing " + section + ".");
            }
        }
        return errors;
    }

    private static void checkSkill(List<String> errors, String name, String content) {
        if (content == null) {
            errors.add("Missing skill " + name + ".");
            return;
        }
        if (!SKILL_NAME.matcher(name).matches() || name.length() > 64
                || !content.startsWith("---\nname: " + name + "\ndescription: ")) {
            errors.add("Invalid metadata for skill " + name + ".");
            return;
        }
        int start = content.indexOf("description: ") + "description: ".length();
        int end = content.indexOf('\n', start);
        if (end < 0 || content.substring(start, end).isBlank()
                || end - start > 1024 || !content.startsWith("---\n", end + 1)) {
            errors.add("Invalid description or frontmatter for skill " + name + ".");
        }
    }

    private static int checkOrdered(List<String> errors, String content, int previous,
                                    String row, String label) {
        int position = content.indexOf(row, previous + 1);
        if (position < 0) {
            errors.add("Missing or out-of-order row in " + label + ": " + row);
            return previous;
        }
        return position;
    }

    private static void expectValid(Map<String, String> files) {
        List<String> errors = validate(files);
        if (!errors.isEmpty()) {
            throw new AssertionError(String.join("\n", errors));
        }
    }

    private static void expectInvalid(Map<String, String> original, String description,
                                      String key, String replacement) {
        Map<String, String> mutated = new LinkedHashMap<>(original);
        if (replacement == null) {
            mutated.remove(key);
        } else {
            mutated.put(key, replacement);
        }
        if (validate(mutated).isEmpty()) {
            throw new AssertionError("Did not detect " + description + ".");
        }
    }
}
