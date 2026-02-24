package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.workspace.EditorInfo;

import java.util.List;

public class EditorListCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<EditorInfo> infos = ctx.getWorkspace().listEditors();
        boolean v2 = false;
        var args = ctx.getArgs();
        if (!args.isEmpty() && (args.get(0).equalsIgnoreCase("v2") || args.get(0).equalsIgnoreCase("alt"))) {
            v2 = true;
        }
        StringBuilder sb = new StringBuilder();
        for (EditorInfo i : infos) {
            if (v2) {
                if (i.active()) sb.append("> "); else sb.append("  ");
                sb.append(i.path());
                if (i.active()) sb.append('*');
            } else {
                if (i.active()) sb.append("* ");
                sb.append(i.path());
                if (i.modified()) sb.append(" [modified]");
            }
            // 叠加时长信息
            try {
                lab1.infra.Statistics stats = lab1.infra.Statistics.getInstance();
                long ms = stats.getDurationMs(i.path());
                String dur = stats.formatDuration(ms);
                sb.append(" (").append(dur).append(")");
            } catch (Exception ignored) {}
            sb.append(System.lineSeparator());
        }
        return CommandResult.ok(sb.toString());
    }
}
