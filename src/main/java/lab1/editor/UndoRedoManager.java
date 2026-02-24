package lab1.editor;

import java.util.ArrayDeque;
import java.util.Deque;

public class UndoRedoManager {
    private final Deque<UndoableCommand> undoStack = new ArrayDeque<>();
    private final Deque<UndoableCommand> redoStack = new ArrayDeque<>();

    public void apply(UndoableCommand cmd, TextEditor editor) {
        cmd.doIt(editor);
        undoStack.push(cmd);
        redoStack.clear();
    }

    public void undo(TextEditor editor) {
        if (undoStack.isEmpty()) return;
        UndoableCommand cmd = undoStack.pop();
        cmd.undo(editor);
        redoStack.push(cmd);
    }

    public void redo(TextEditor editor) {
        if (redoStack.isEmpty()) return;
        UndoableCommand cmd = redoStack.pop();
        cmd.doIt(editor);
        undoStack.push(cmd);
    }

    public void clearRedoOnNewAction() {
        redoStack.clear();
    }
}
