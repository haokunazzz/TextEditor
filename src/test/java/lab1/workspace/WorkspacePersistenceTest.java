package lab1.workspace;

import lab1.cli.CommandDispatcher;
import lab1.cli.ParsedCommand;
import lab1.commands.InitCommand;
import lab1.commands.LogOnCommand;
import lab1.commands.SaveCommand;
import lab1.infra.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WorkspacePersistenceTest {
    @Test
    void workspace_memento_restore_logging_and_active(@TempDir Path tmp) throws Exception {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        CommandDispatcher dispatcher = new CommandDispatcher();
        dispatcher.register("init", new InitCommand());
        dispatcher.register("log-on", new LogOnCommand());
        dispatcher.register("save", new SaveCommand());

        Path f1 = tmp.resolve("f1.txt");
        Path f2 = tmp.resolve("f2.txt");
        dispatcher.dispatch(new ParsedCommand("init", List.of(f1.toString())), ws);
        dispatcher.dispatch(new ParsedCommand("init", List.of(f2.toString())), ws);
        ws.edit(f1.toString());
        ws.getEditor(f1.toString()).setLoggingEnabled(true);
        WorkspaceMemento m = ws.toMemento();

        Workspace ws2 = new Workspace(new EventBus());
        ws2.restore(m);
        assertNotNull(ws2.getActiveEditor());
        assertEquals(f1.toString(), ws2.getActiveEditor().getPath());
        assertTrue(ws2.getEditor(f1.toString()).isLoggingEnabled());
        assertNotNull(ws2.getEditor(f2.toString()));
    }
}
