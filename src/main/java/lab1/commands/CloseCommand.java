package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;

import java.util.List;

public class CloseCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> args = ctx.getArgs();
        String file = null;
        if (args.size() == 1) file = args.get(0);
        if (file == null) {
            if (ctx.getWorkspace().getActiveEditor() == null) return CommandResult.error("无活动文件");
            file = ctx.getWorkspace().getActiveEditor().getPath();
        }
        // 注意：交互式 y/n 提示后续在 REPL 层扩展，这里先直接关闭
        ctx.getWorkspace().close(file);
        return CommandResult.ok();
    }
}
