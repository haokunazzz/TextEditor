package lab1.infra;

import lab1.cli.CommandDispatcher;
import lab1.cli.ParsedCommand;
import lab1.commands.DirTreeCommand;
import lab1.infra.EventBus;
import lab1.workspace.Workspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class DirTreeCommandTest {
    @Test
    void print_ascii_tree(@TempDir Path tmp) throws Exception {
        // 构造目录结构
        Path sub = tmp.resolve("sub");
        Files.createDirectory(sub);
        Files.writeString(tmp.resolve("a.txt"), "A");
        Files.writeString(sub.resolve("b.txt"), "B");

        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        CommandDispatcher d = new CommandDispatcher();
        d.register("dir-tree", new DirTreeCommand());

        var r = d.dispatch(new ParsedCommand("dir-tree", java.util.List.of(tmp.toString())), ws);
        assertTrue(r.isSuccess());
        String out = r.getMessage().orElse("");
        assertTrue(out.contains("└── sub") || out.contains("├── sub"));
        assertTrue(out.contains("a.txt"));
        assertTrue(out.contains("b.txt"));
    }
}
