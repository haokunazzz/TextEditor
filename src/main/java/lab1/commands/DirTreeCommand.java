package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;

import java.nio.file.Path;
import java.nio.file.Paths;

public class DirTreeCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        Path path;
        try {
            if (ctx.getArgs().isEmpty()) {
                path = Paths.get(".");
            } else if (ctx.getArgs().size() == 1) {
                path = Paths.get(ctx.getArgs().get(0));
            } else {
                return CommandResult.error("用法: dir-tree [path]");
            }
            String output = ctx.getWorkspace().dirTree(path);
            return CommandResult.ok(output);
        } catch (Exception ex) {
            return CommandResult.error("目录树生成失败: " + ex.getMessage());
        }
    }
}
