package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.editor.Editor;

import java.util.List;

public class ReplaceCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> args = ctx.getArgs();
        if (args.size() != 3) return CommandResult.error("用法: replace line:col len \"text\"");
        Editor ed = ctx.getWorkspace().getActiveEditor();
        if (ed == null) return CommandResult.error("无活动文件");
        int[] lc = parseLineCol(args.get(0));
        if (lc == null) return CommandResult.error("范围参数错误，应为 line:col");
        int len;
        try { len = Integer.parseInt(args.get(1)); } catch (NumberFormatException e) { return CommandResult.error("len 必须是数字"); }
        ed.replace(lc[0], lc[1], len, args.get(2));
        return CommandResult.ok();
    }

    private int[] parseLineCol(String s) {
        String[] parts = s.split(":");
        if (parts.length != 2) return null;
        try {
            int l = Integer.parseInt(parts[0]);
            int c = Integer.parseInt(parts[1]);
            if (l <= 0 || c <= 0) return null;
            return new int[]{l, c};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
