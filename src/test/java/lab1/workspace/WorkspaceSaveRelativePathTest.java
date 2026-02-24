package lab1.workspace;

import lab1.cli.CommandDispatcher;
import lab1.cli.ParsedCommand;
import lab1.commands.InitCommand;
import lab1.commands.SaveCommand;
import lab1.infra.EventBus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WorkspaceSaveRelativePathTest {
    @Test
    void save_relative_file_in_current_dir_should_not_throw() {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        CommandDispatcher d = new CommandDispatcher();
        d.register("init", new InitCommand());
        d.register("save", new SaveCommand());

        assertTrue(d.dispatch(new ParsedCommand("init", java.util.List.of("rel_test.txt")), ws).isSuccess());
        assertTrue(ws.getActiveEditor().isModified());
        // 不应抛出空指针异常
        assertTrue(d.dispatch(new ParsedCommand("save", java.util.List.of()), ws).isSuccess());
        assertFalse(ws.getActiveEditor().isModified());
        // 文件存在于当前工作目录
        java.nio.file.Path p = java.nio.file.Paths.get("rel_test.txt");
        assertTrue(java.nio.file.Files.exists(p));
        // 清理（可选）
        try { java.nio.file.Files.deleteIfExists(p); } catch (Exception ignored) {}
    }
}
