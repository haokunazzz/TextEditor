package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;

import java.io.IOException;
import java.util.List;

public class SaveCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> args = ctx.getArgs();
        String target = null;
        if (args.size() == 1) target = args.get(0);
        try {
            ctx.getWorkspace().save(target);
            return CommandResult.ok();
        } catch (IOException e) {
            return CommandResult.error("保存失败: " + e.getMessage());
        }
    }
}
