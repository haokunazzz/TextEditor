package lab1.infra;

import lab1.cli.CommandDispatcher;
import lab1.cli.CommandParser;
import lab1.cli.ParsedCommand;
import lab1.commands.*;
import lab1.core.CommandExecutedEvent;
import lab1.core.FileClosedEvent;
import lab1.core.FileLoadedEvent;
import lab1.core.FileSavedEvent;
import lab1.core.SessionStartedEvent;
import lab1.core.CommandResult;
import lab1.infra.EventBus;
import lab1.workspace.Workspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class EventsTest {
    @Test
    void publish_events_on_operations(@TempDir Path tmp) throws Exception {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        AtomicInteger executed = new AtomicInteger();
        AtomicInteger loaded = new AtomicInteger();
        AtomicInteger saved = new AtomicInteger();
        AtomicInteger closed = new AtomicInteger();
        bus.subscribe(CommandExecutedEvent.class, e -> executed.incrementAndGet());
        bus.subscribe(FileLoadedEvent.class, e -> loaded.incrementAndGet());
        bus.subscribe(FileSavedEvent.class, e -> saved.incrementAndGet());
        bus.subscribe(FileClosedEvent.class, e -> closed.incrementAndGet());
        bus.publish(new SessionStartedEvent());

        CommandParser parser = new CommandParser();
        CommandDispatcher d = new CommandDispatcher();
        d.register("load", new LoadCommand());
        d.register("append", new AppendCommand());
        d.register("save", new SaveCommand());
        d.register("close", new CloseCommand());
        d.register("init", new InitCommand());

        Path f1 = tmp.resolve("a.txt");
        Files.writeString(f1, "hello");
        dispatchAndPublish(d, parser, ws, bus, "load " + f1);
        dispatchAndPublish(d, parser, ws, bus, "append \"X\"");
        dispatchAndPublish(d, parser, ws, bus, "save");
        Path f2 = tmp.resolve("b.txt");
        dispatchAndPublish(d, parser, ws, bus, "init " + f2);
        dispatchAndPublish(d, parser, ws, bus, "close " + f1);

        // Executed events published for: load, append, save, init, close
        assertEquals(5, executed.get());
        assertEquals(1, loaded.get());
        assertEquals(1, saved.get());
        assertEquals(1, closed.get());
    }

    private void dispatchAndPublish(CommandDispatcher d, CommandParser parser, Workspace ws, EventBus bus, String raw) {
        ParsedCommand pc = parser.parse(raw);
        CommandResult r = d.dispatch(pc, ws);
        if (r.isSuccess()) {
            String activePath = ws.getActiveEditor() == null ? null : ws.getActiveEditor().getPath();
            bus.publish(new CommandExecutedEvent(raw, activePath));
        }
    }
}
