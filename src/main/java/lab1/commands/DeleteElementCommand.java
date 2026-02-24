package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.editor.XmlEditor;

public class DeleteElementCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        var a = ctx.getArgs();
        if (a.size() < 1) return CommandResult.error("用法: delete-element <elementId>\n");
        var ed = ctx.getWorkspace().getActiveEditor();
        if (!(ed instanceof XmlEditor)) return CommandResult.error("当前活动文件不是 XML\n");
        try {
            ((XmlEditor) ed).deleteElement(a.get(0));
            return CommandResult.ok();
        } catch (Exception ex) {
            return CommandResult.error(ex.getMessage() + "\n");
        }
    }
}
