package lab1.commands;

import lab1.cli.CommandDispatcher;
import lab1.cli.CommandParser;
import lab1.core.CommandResult;
import lab1.infra.EventBus;
import lab1.workspace.Workspace;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class XmlCommandsTest {
    @Test
    public void testXmlInsertAppendTree() throws Exception {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        CommandParser parser = new CommandParser();
        CommandDispatcher dispatcher = new CommandDispatcher();
        dispatcher.register("init", new InitCommand());
        dispatcher.register("append-child", new AppendChildCommand());
        dispatcher.register("insert-before", new InsertBeforeCommand());
        dispatcher.register("xml-tree", new XmlTreeCommand());

        CommandResult r = dispatcher.dispatch(parser.parse("init xml sample.xml"), ws);
        assertTrue(r.isSuccess());

        dispatcher.dispatch(parser.parse("append-child book book1 root"), ws);
        dispatcher.dispatch(parser.parse("append-child title title1 book1 \"Everyday Italian\""), ws);
        dispatcher.dispatch(parser.parse("insert-before book newBook book1 \"\""), ws);

        CommandResult tree = dispatcher.dispatch(parser.parse("xml-tree"), ws);
        assertTrue(tree.isSuccess());
        String out = tree.getMessage().orElse("");
        assertTrue(out.contains("book [id=\"newBook\""));
        assertTrue(out.contains("title [id=\"title1\""));
        assertTrue(out.contains("\"Everyday Italian\""));
    }
}
