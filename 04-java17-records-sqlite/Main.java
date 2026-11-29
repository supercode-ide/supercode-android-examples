// SuperCode IDE — Java 17 Records & Sealed Hierarchy Demo
// Run directly offline inside SuperCode IDE (ECJ + D8 local bytecode engine).
// Docs: https://supercode-ide.github.io/java-ide.html

import java.util.List;

public class Main {
    sealed interface BuildEvent permits CompileOk, CompileError {}

    record CompileOk(String target, long elapsedMs) implements BuildEvent {}
    record CompileError(String target, int line, String reason) implements BuildEvent {}

    static String formatEvent(BuildEvent ev) {
        if (ev instanceof CompileOk ok) {
            return "[OK] " + ok.target() + " built in " + ok.elapsedMs() + "ms";
        } else if (ev instanceof CompileError err) {
            return "[ERR] " + err.target() + ":" + err.line() + " -> " + err.reason();
        }
        return ev.toString();
    }

    public static void main(String[] args) {
        List<BuildEvent> pipeline = List.of(
            new CompileOk("Main.java", 42),
            new CompileOk("SqliteRepo.java", 19),
            new CompileError("Draft.java", 14, "Missing semicolon")
        );
        System.out.println("=== SuperCode Java 17 Offline Pipeline ===");
        pipeline.stream().map(Main::formatEvent).forEach(System.out::println);
    }
}
