package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;

import java.util.List;

public class InitCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> args = ctx.getArgs();
        if (args.isEmpty()) return CommandResult.error("用法: init <text|xml> <file> [with-log]");
        String file;
        boolean withLog = false;
        if (args.size() >= 2 && (args.get(0).equals("text") || args.get(0).equals("xml"))) {
            file = args.get(1);
            withLog = args.size() > 2 && args.get(2).equals("with-log");
        } else {
            // 兼容 Lab1：init <file> [with-log]
            file = args.get(0);
            withLog = args.size() > 1 && args.get(1).equals("with-log");
        }
        // 根据类型初始化
        ctx.getWorkspace().init(file, withLog);
        return CommandResult.ok();
    }
}
