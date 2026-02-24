package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;

public class RedoCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        if (ctx.getWorkspace().getActiveEditor() == null) return CommandResult.error("无活动文件");
        ctx.getWorkspace().redo();
        return CommandResult.ok();
    }
}
