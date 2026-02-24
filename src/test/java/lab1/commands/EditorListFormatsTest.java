package lab1.commands;

import lab1.cli.CommandDispatcher;
import lab1.cli.CommandParser;
import lab1.core.CommandResult;
import lab1.infra.EventBus;
import lab1.workspace.Workspace;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EditorListFormatsTest {
    @Test
    public void testEditorListFormats() throws Exception {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        CommandParser parser = new CommandParser();
        CommandDispatcher dispatcher = new CommandDispatcher();
        dispatcher.register("init", new InitCommand());
        dispatcher.register("editor-list", new EditorListCommand());
        ws.init("a.txt", false);
        ws.init("b.xml", false);
        ws.edit("a.txt");
        CommandResult r1 = dispatcher.dispatch(parser.parse("editor-list"), ws);
        assertTrue(r1.isSuccess());
        String s1 = r1.getMessage().orElse("");
        assertTrue(s1.contains("* a.txt"));
        assertTrue(s1.contains("b.xml"));
        CommandResult r2 = dispatcher.dispatch(parser.parse("editor-list v2"), ws);
        String s2 = r2.getMessage().orElse("");
        assertTrue(s2.contains("> a.txt*"));
    }
}
