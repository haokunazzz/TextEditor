package lab1.commands;

import lab1.cli.CommandDispatcher;
import lab1.cli.ParsedCommand;
import lab1.core.CommandResult;
import lab1.editor.TextEditor;
import lab1.infra.EventBus;
import lab1.workspace.Workspace;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EditCommandsTest {

    @Test
    void append_insert_delete_replace_and_undo_redo() {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        CommandDispatcher d = new CommandDispatcher();
        d.register("init", new InitCommand());
        d.register("append", new AppendCommand());
        d.register("insert", new InsertCommand());
        d.register("delete", new DeleteCommand());
        d.register("replace", new ReplaceCommand());
        d.register("undo", new UndoCommand());
        d.register("redo", new RedoCommand());

        // init
        CommandResult r0 = d.dispatch(new ParsedCommand("init", java.util.List.of("mem.txt")), ws);
        assertTrue(r0.isSuccess());
        TextEditor ed = (TextEditor) ws.getActiveEditor();

        // append two lines
        assertTrue(d.dispatch(new ParsedCommand("append", java.util.List.of("Hello")), ws).isSuccess());
        assertTrue(d.dispatch(new ParsedCommand("append", java.util.List.of("World")), ws).isSuccess());
        assertEquals("Hello\nWorld", ed.getBuffer().dump());

        // insert in first line
        assertTrue(d.dispatch(new ParsedCommand("insert", java.util.List.of("1:6", "!")), ws).isSuccess());
        assertEquals("Hello!\nWorld", ed.getBuffer().dump());

        // delete in second line
        assertTrue(d.dispatch(new ParsedCommand("delete", java.util.List.of("2:4", "2")), ws).isSuccess());
        assertEquals("Hello!\nWor", ed.getBuffer().dump());

        // replace first line start 1:1 len 5 with "Hi"
        assertTrue(d.dispatch(new ParsedCommand("replace", java.util.List.of("1:1", "5", "Hi")), ws).isSuccess());
        assertEquals("Hi!\nWor", ed.getBuffer().dump());

        // undo x3
        assertTrue(d.dispatch(new ParsedCommand("undo", java.util.List.of()), ws).isSuccess());
        assertEquals("Hello!\nWor", ed.getBuffer().dump());
        assertTrue(d.dispatch(new ParsedCommand("undo", java.util.List.of()), ws).isSuccess());
        assertEquals("Hello!\nWorld", ed.getBuffer().dump());
        assertTrue(d.dispatch(new ParsedCommand("undo", java.util.List.of()), ws).isSuccess());
        assertEquals("Hello\nWorld", ed.getBuffer().dump());

        // redo x3
        assertTrue(d.dispatch(new ParsedCommand("redo", java.util.List.of()), ws).isSuccess());
        assertEquals("Hello!\nWorld", ed.getBuffer().dump());
        assertTrue(d.dispatch(new ParsedCommand("redo", java.util.List.of()), ws).isSuccess());
        assertEquals("Hello!\nWor", ed.getBuffer().dump());
        assertTrue(d.dispatch(new ParsedCommand("redo", java.util.List.of()), ws).isSuccess());
        assertEquals("Hi!\nWor", ed.getBuffer().dump());
    }
}
