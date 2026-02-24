package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.editor.XmlEditor;

import java.util.List;

public class EditTextCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        List<String> a = ctx.getArgs();
        if (a.size() < 2) return CommandResult.error("用法: edit-text <elementId> \"text\"\n");
        var ed = ctx.getWorkspace().getActiveEditor();
        if (!(ed instanceof XmlEditor)) return CommandResult.error("当前活动文件不是 XML\n");
        try {
            ((XmlEditor) ed).editText(a.get(0), a.get(1));
            return CommandResult.ok();
        } catch (Exception ex) {
            return CommandResult.error(ex.getMessage() + "\n");
        }
    }
}
