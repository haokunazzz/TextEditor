package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.editor.XmlEditor;

import java.util.List;

public class AppendChildCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> a = ctx.getArgs();
        if (a.size() < 3) return CommandResult.error("用法: append-child <tag> <newId> <parentId> [\"text\"]\n");
        var ed = ctx.getWorkspace().getActiveEditor();
        if (!(ed instanceof XmlEditor)) return CommandResult.error("当前活动文件不是 XML\n");
        String tag = a.get(0), newId = a.get(1), parentId = a.get(2);
        String text = a.size() > 3 ? a.get(3) : null;
        try {
            ((XmlEditor) ed).appendChild(tag, newId, parentId, text);
            return CommandResult.ok();
        } catch (Exception ex) {
            return CommandResult.error(ex.getMessage() + "\n");
        }
    }
}
