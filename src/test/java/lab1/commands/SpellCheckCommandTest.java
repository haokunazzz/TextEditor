package lab1.commands;

import lab1.cli.CommandDispatcher;
import lab1.cli.CommandParser;
import lab1.core.CommandResult;
import lab1.infra.EventBus;
import lab1.workspace.Workspace;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SpellCheckCommandTest {
    @Test
    public void testSpellCheckTextAndXml() throws Exception {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        CommandParser parser = new CommandParser();
        CommandDispatcher dispatcher = new CommandDispatcher();
        dispatcher.register("init", new InitCommand());
        dispatcher.register("append-child", new AppendChildCommand());
        dispatcher.register("edit-text", new EditTextCommand());
        dispatcher.register("spell-check", new SpellCheckCommand());

        // Text
        dispatcher.dispatch(parser.parse("init note.txt"), ws);
        new AppendCommand().execute(new lab1.core.CommandContext(ws, java.util.List.of("recieve occured")));
        CommandResult rt = dispatcher.dispatch(parser.parse("spell-check"), ws);
        assertTrue(rt.isSuccess());
        String out = rt.getMessage().orElse("");
        assertTrue(out.contains("recieve"));
        assertTrue(out.contains("occurred"));

        // XML
        dispatcher.dispatch(parser.parse("init xml doc.xml"), ws);
        dispatcher.dispatch(parser.parse("append-child title t1 root \"Itallian\""), ws);
        CommandResult rx = dispatcher.dispatch(parser.parse("spell-check"), ws);
        assertTrue(rx.isSuccess());
        String outx = rx.getMessage().orElse("");
        assertTrue(outx.contains("元素 t1"));
        assertTrue(outx.contains("Italian"));
    }
}
