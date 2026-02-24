package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;

import java.util.List;

public class LoadCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> args = ctx.getArgs();
        if (args.size() != 1) return CommandResult.error("用法: load <file>");
        ctx.getWorkspace().load(args.get(0));
        return CommandResult.ok();
    }
}
