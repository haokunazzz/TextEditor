package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;

import java.util.List;

public class EditCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> args = ctx.getArgs();
        if (args.size() != 1) return CommandResult.error("用法: edit <file>");
        String file = args.get(0);
        if (ctx.getWorkspace().getActiveEditor() != null && file.equals(ctx.getWorkspace().getActiveEditor().getPath())) {
            return CommandResult.ok();
        }
        // 只能切换到已打开的文件
        var list = ctx.getWorkspace().listEditors();
        boolean opened = list.stream().anyMatch(e -> e.path().equals(file));
        if (!opened) return CommandResult.error("文件未打开: " + file);
        ctx.getWorkspace().edit(file);
        return CommandResult.ok();
    }
}
