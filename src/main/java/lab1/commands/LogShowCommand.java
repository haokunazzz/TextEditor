package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class LogShowCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> args = ctx.getArgs();
        String targetPath;
        if (args.size() > 1) return CommandResult.error("用法: log-show [file]");
        if (args.size() == 1) {
            targetPath = args.get(0);
        } else {
            var ed = ctx.getWorkspace().getActiveEditor();
            if (ed == null) return CommandResult.error("无活动文件");
            targetPath = ed.getPath();
        }
        Path logPath = toLogPath(Paths.get(targetPath));
        try {
            if (!Files.exists(logPath)) return CommandResult.ok("");
            String content = Files.readString(logPath, StandardCharsets.UTF_8);
            return CommandResult.ok(content);
        } catch (IOException e) {
            return CommandResult.error("读取日志失败: " + e.getMessage());
        }
    }

    private static Path toLogPath(Path filePath) {
        Path parent = filePath.getParent();
        String fname = filePath.getFileName().toString();
        String logName = "." + fname + ".log";
        return parent == null ? Paths.get(logName) : parent.resolve(logName);
    }
}
