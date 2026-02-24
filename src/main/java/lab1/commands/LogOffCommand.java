package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.workspace.EditorInfo;

import java.util.List;

public class LogOffCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> args = ctx.getArgs();
        String target = null;
        if (args.size() > 1) return CommandResult.error("用法: log-off [file]");
        if (args.size() == 1) {
            target = args.get(0);
            boolean opened = false;
            for (EditorInfo i : ctx.getWorkspace().listEditors()) {
                if (i.path().equals(target)) { opened = true; break; }
            }
            if (!opened) return CommandResult.error("文件未打开: " + target);
            ctx.getWorkspace().setLogging(target, false);
            return CommandResult.ok();
        }
        var ed = ctx.getWorkspace().getActiveEditor();
        if (ed == null) return CommandResult.error("无活动文件");
        ed.setLoggingEnabled(false);
        return CommandResult.ok();
    }
}
