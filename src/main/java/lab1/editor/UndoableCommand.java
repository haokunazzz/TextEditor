package lab1.editor;

public interface UndoableCommand {
    void doIt(TextEditor editor);
    void undo(TextEditor editor);
}
