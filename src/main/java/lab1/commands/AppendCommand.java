package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.editor.Editor;

import java.util.List;

public class AppendCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> args = ctx.getArgs();
        if (args.size() != 1) return CommandResult.error("用法: append \"text\"");
        Editor ed = ctx.getWorkspace().getActiveEditor();
        if (ed == null) return CommandResult.error("无活动文件");
        ed.append(args.get(0));
        return CommandResult.ok();
    }
}
