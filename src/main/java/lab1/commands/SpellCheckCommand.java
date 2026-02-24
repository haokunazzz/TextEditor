package lab1.commands;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.editor.TextEditor;
import lab1.editor.XmlEditor;
import lab1.infra.SimpleSpellChecker;
import lab1.infra.SpellChecker;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SpellCheckCommand implements Command {
    private final SpellChecker checker = new SimpleSpellChecker();

    @Override
    public CommandResult execute(CommandContext ctx) {
        String target = null;
        if (!ctx.getArgs().isEmpty()) target = ctx.getArgs().get(0);
        var ed = target == null ? ctx.getWorkspace().getActiveEditor() : ctx.getWorkspace().getEditor(target);
        if (ed == null) return CommandResult.error("未找到目标文件\n");
        try {
            if (ed instanceof XmlEditor) {
                // 仅检查文本节点：使用打印树作为来源的回退实现（因 DOM 未暴露遍历接口）
                List<String> lines = ((XmlEditor) ed).printTree();
                Map<String, String> texts = new LinkedHashMap<>();
                // 解析形如:  ... [id="title1" ...] 下一行可能包含 └── "Text"
                String lastId = null;
                for (String ln : lines) {
                    int idPos = ln.indexOf("[id=\"");
                    if (idPos >= 0) {
                        int end = ln.indexOf("\"", idPos + 5);
                        if (end > idPos) lastId = ln.substring(idPos + 5, end);
                    }
                    int quotePos = ln.indexOf("\"");
                    if (quotePos >= 0 && ln.trim().startsWith("└── \"")) {
                        int lastQuote = ln.lastIndexOf("\"");
                        if (lastQuote > quotePos) {
                            String text = ln.substring(quotePos + 1, lastQuote);
                            if (lastId != null) texts.put(lastId, text);
                        }
                    }
                }
                var issues = checker.checkXmlElements(texts);
                StringBuilder sb = new StringBuilder();
                sb.append("拼写检查结果:\n");
                for (var i : issues) sb.append(i.toString()).append('\n');
                return CommandResult.ok(sb.toString());
            } else if (ed instanceof TextEditor) {
                // 文本：直接检查整个文件内容（从缓冲或磁盘）
                String content;
                if (ed.getPath() != null && Files.exists(Paths.get(ed.getPath()))) {
                    content = Files.readString(Paths.get(ed.getPath()));
                } else {
                    content = ((TextEditor) ed).getBuffer().dump();
                }
                var issues = checker.checkText(content);
                StringBuilder sb = new StringBuilder();
                sb.append("拼写检查结果:\n");
                for (var i : issues) sb.append(i.toString()).append('\n');
                return CommandResult.ok(sb.toString());
            } else {
                return CommandResult.error("不支持的编辑器类型\n");
            }
        } catch (Exception ex) {
            return CommandResult.error("拼写检查失败: " + ex.getMessage() + "\n");
        }
    }
}
