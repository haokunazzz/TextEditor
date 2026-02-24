package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.editor.XmlEditor;

public class XmlTreeCommand implements Command {
    @Override
    public CommandResult execute(CommandContext ctx) {
        var ed = ctx.getWorkspace().getActiveEditor();
        if (!(ed instanceof XmlEditor)) return CommandResult.error("当前活动文件不是 XML\n");
        java.util.List<String> lines = ((XmlEditor) ed).printTree();
        String out = String.join(System.lineSeparator(), lines) + System.lineSeparator();
        return CommandResult.ok(out);
    }
}
