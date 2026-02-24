package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.editor.Editor;

import java.util.List;

public class ShowCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        Editor ed = ctx.getWorkspace().getActiveEditor();
        if (ed == null) {
            return CommandResult.error("无活动文件");
        }
        Integer start = null, end = null;
        List<String> args = ctx.getArgs();
        if (args.size() >= 1) {
            String range = args.get(0);
            String[] parts = range.split(":");
            if (parts.length == 2) {
                try {
                    start = Integer.parseInt(parts[0]);
                    end = Integer.parseInt(parts[1]);
                    if (start <= 0 || end <= 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    return CommandResult.error("范围参数错误，应为 start:end，且从1开始");
                }
            } else {
                return CommandResult.error("范围参数错误，应为 start:end");
            }
        }
        List<String> lines = ed.show(start, end);
        int lineNo = (start == null ? 1 : start);
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(lineNo).append(": ").append(line).append(System.lineSeparator());
            lineNo++;
        }
        return CommandResult.ok(sb.toString());
    }
}
