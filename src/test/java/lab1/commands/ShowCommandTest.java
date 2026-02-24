package lab1.commands;

import lab1.cli.CommandDispatcher;
import lab1.cli.ParsedCommand;
import lab1.core.CommandResult;
import lab1.editor.TextEditor;
import lab1.infra.EventBus;
import lab1.workspace.Workspace;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ShowCommandTest {

    @Test
    void show_full_and_range() {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        // 准备一个活动文件
        ws.init("mem.txt", false);
        TextEditor ed = (TextEditor) ws.getActiveEditor();
        ed.getBuffer().load("Hello world\nThis is line 2\nThis is line 3");

        CommandDispatcher d = new CommandDispatcher();
        d.register("show", new ShowCommand());

        // show 全文
        CommandResult r1 = d.dispatch(new ParsedCommand("show", java.util.List.of()), ws);
        assertTrue(r1.isSuccess());
        String out1 = r1.getMessage().orElse("");
        assertTrue(out1.contains("1: Hello world"));
        assertTrue(out1.contains("3: This is line 3"));

        // show 1:2
        CommandResult r2 = d.dispatch(new ParsedCommand("show", java.util.List.of("1:2")), ws);
        String out2 = r2.getMessage().orElse("");
        assertTrue(out2.contains("1: Hello world"));
        assertTrue(out2.contains("2: This is line 2"));
        assertFalse(out2.contains("3: This is line 3"));
    }

    @Test
    void show_without_active_editor() {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        CommandDispatcher d = new CommandDispatcher();
        d.register("show", new ShowCommand());
        CommandResult r = d.dispatch(new ParsedCommand("show", java.util.List.of()), ws);
        assertFalse(r.isSuccess());
        assertEquals("无活动文件", r.getMessage().orElse(""));
    }
}
