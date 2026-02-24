package lab1.editor;

import java.util.List;
import java.util.function.Consumer;

public class TextEditor implements Editor {
    private final TextBuffer buffer = new TextBuffer();
    private final UndoRedoManager undoMgr = new UndoRedoManager();
    private boolean modified;
    private boolean loggingEnabled;
    private String path;

    @Override
    public void append(String text) {
        applyMutation(buf -> buf.appendLine(text));
    }

    @Override
    public void insert(int line, int col, String text) {
        applyMutation(buf -> buf.insert(line, col, text));
    }

    @Override
    public void delete(int line, int col, int len) {
        applyMutation(buf -> buf.delete(line, col, len));
    }

    @Override
    public void replace(int line, int col, int len, String text) {
        applyMutation(buf -> buf.replace(line, col, len, text));
    }

    @Override
    public List<String> show(Integer start, Integer end) {
        int s = start == null ? 1 : start;
        int e = end == null ? Math.max(1, buffer.size()) : end;
        return buffer.slice(s, e);
    }

    @Override
    public boolean isModified() {
        return modified;
    }

    @Override
    public void setLoggingEnabled(boolean enabled) {
        this.loggingEnabled = enabled;
    }

    @Override
    public boolean isLoggingEnabled() {
        return loggingEnabled;
    }

    @Override
    public void undo() {
        undoMgr.undo(this);
    }

    @Override
    public void redo() {
        undoMgr.redo(this);
    }

    @Override
    public String getPath() {
        return path;
    }

    @Override
    public void setPath(String path) {
        this.path = path;
    }

    public TextBuffer getBuffer() {
        return buffer;
    }

    public UndoRedoManager getUndoMgr() {
        return undoMgr;
    }

    public void setModified(boolean modified) {
        this.modified = modified;
    }

    private void applyMutation(Consumer<TextBuffer> mutation) {
        // 使用缓冲区快照做撤销/重做的备份，便于覆盖多行变更
        String before = buffer.dump();
        UndoableCommand cmd = new UndoableCommand() {
            private String prev;
            private String next;

            @Override
            public void doIt(TextEditor editor) {
                // 首次执行计算 next；redo 直接应用 next
                if (prev == null) prev = before;
                if (next == null) {
                    editor.getBuffer().load(prev);
                    mutation.accept(editor.getBuffer());
                    next = editor.getBuffer().dump();
                }
                editor.getBuffer().load(next);
                editor.setModified(true);
            }

            @Override
            public void undo(TextEditor editor) {
                editor.getBuffer().load(prev == null ? before : prev);
                editor.setModified(true);
            }
        };
        undoMgr.apply(cmd, this);
    }
}
