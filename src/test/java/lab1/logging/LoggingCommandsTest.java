package lab1.logging;

import lab1.cli.CommandDispatcher;
import lab1.cli.CommandParser;
import lab1.cli.ParsedCommand;
import lab1.commands.*;
import lab1.core.CommandExecutedEvent;
import lab1.core.CommandResult;
import lab1.infra.EventBus;
import lab1.infra.LogObserver;
import lab1.workspace.Workspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class LoggingCommandsTest {

    static class Harness {
        final EventBus bus = new EventBus();
        final Workspace ws = new Workspace(bus);
        final CommandParser parser = new CommandParser();
        final CommandDispatcher dispatcher = new CommandDispatcher();
        final LogObserver observer = new LogObserver(ws);

        Harness() {
            bus.subscribe(lab1.core.CommandExecutedEvent.class, observer::onCommandExecuted);
            bus.subscribe(lab1.core.FileSavedEvent.class, observer::onFileSaved);
            dispatcher.register("init", new InitCommand());
            dispatcher.register("append", new AppendCommand());
            dispatcher.register("save", new SaveCommand());
            dispatcher.register("log-on", new LogOnCommand());
            dispatcher.register("log-off", new LogOffCommand());
            dispatcher.register("log-show", new LogShowCommand());
        }

        CommandResult runRaw(String raw) {
            ParsedCommand pc = parser.parse(raw);
            CommandResult r = dispatcher.dispatch(pc, ws);
            if (r.isSuccess()) {
                String activePath = ws.getActiveEditor() == null ? null : ws.getActiveEditor().getPath();
                bus.publish(new CommandExecutedEvent(raw, activePath));
            }
            return r;
        }
    }

    @Test
    void init_with_log_and_write_then_show(@TempDir Path tmp) throws Exception {
        Harness h = new Harness();
        Path file = tmp.resolve("demo.txt");
        assertTrue(h.runRaw("init " + file + " with-log").isSuccess());
        assertTrue(h.runRaw("append \"Line1 content\"").isSuccess());
        assertTrue(h.runRaw("save").isSuccess());
        CommandResult showLog = h.runRaw("log-show");
        assertTrue(showLog.isSuccess());
        String log = showLog.getMessage().orElse("");
        assertTrue(log.contains("session start at"));
        assertTrue(log.contains("append \"Line1 content\""));
        assertTrue(log.contains("save"));
    }

    @Test
    void manual_log_on_off(@TempDir Path tmp) throws Exception {
        Harness h = new Harness();
        Path file = tmp.resolve("manual.txt");
        assertTrue(h.runRaw("init " + file).isSuccess());
        assertTrue(h.runRaw("append \"A1\"").isSuccess());
        String firstLog = h.runRaw("log-show").getMessage().orElse("");
        assertEquals("", firstLog);
        assertTrue(h.runRaw("log-on").isSuccess());
        assertTrue(h.runRaw("append \"A2 line with space\"").isSuccess());
        assertTrue(h.runRaw("save").isSuccess());
        String log = h.runRaw("log-show").getMessage().orElse("");
        assertTrue(log.contains("A2 line with space"));
        assertTrue(log.contains("save"));
        assertTrue(h.runRaw("log-off").isSuccess());
        assertTrue(h.runRaw("append \"A3 silent\"").isSuccess());
        String afterOff = h.runRaw("log-show").getMessage().orElse("");
        assertFalse(afterOff.contains("A3 silent"));
    }
}
