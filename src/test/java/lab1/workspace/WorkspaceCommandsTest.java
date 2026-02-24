package lab1.workspace;

import lab1.cli.CommandDispatcher;
import lab1.cli.ParsedCommand;
import lab1.commands.*;
import lab1.infra.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class WorkspaceCommandsTest {

    @Test
    void load_existing_and_nonexisting_then_save_and_list(@TempDir Path tmp) throws IOException {
        Path existing = tmp.resolve("lab.txt");
        Files.writeString(existing, "# log\n今天是个写代码的好日子", StandardCharsets.UTF_8);

        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        CommandDispatcher d = new CommandDispatcher();
        d.register("load", new LoadCommand());
        d.register("init", new InitCommand());
        d.register("save", new SaveCommand());
        d.register("edit", new EditCommand());
        d.register("close", new CloseCommand());
        d.register("editor-list", new EditorListCommand());

        // load existing
        assertTrue(d.dispatch(new ParsedCommand("load", java.util.List.of(existing.toString())), ws).isSuccess());
        assertNotNull(ws.getActiveEditor());
        assertTrue(ws.getActiveEditor().isLoggingEnabled());
        assertFalse(ws.getActiveEditor().isModified());

        // init a new buffer and mark modified
        assertTrue(d.dispatch(new ParsedCommand("init", java.util.List.of(tmp.resolve("new.txt").toString())), ws).isSuccess());
        assertTrue(ws.getActiveEditor().isModified());

        // save active (new.txt)
        assertTrue(d.dispatch(new ParsedCommand("save", java.util.List.of()), ws).isSuccess());
        assertFalse(ws.getActiveEditor().isModified());
        assertTrue(Files.exists(tmp.resolve("new.txt")));

        // editor-list output has two files, one active with '*'
        var listOut = d.dispatch(new ParsedCommand("editor-list", java.util.List.of()), ws).getMessage().orElse("");
        assertTrue(listOut.contains("* "));
        assertTrue(listOut.contains(existing.toString()));

        // switch back to existing
        assertTrue(d.dispatch(new ParsedCommand("edit", java.util.List.of(existing.toString())), ws).isSuccess());
        assertEquals(existing.toString(), ws.getActiveEditor().getPath());

        // save all
        assertTrue(d.dispatch(new ParsedCommand("save", java.util.List.of("all")), ws).isSuccess());
    }
}
