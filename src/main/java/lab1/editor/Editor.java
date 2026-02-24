package lab1.editor;

import java.util.List;

public interface Editor {
    void append(String text);
    void insert(int line, int col, String text);
    void delete(int line, int col, int len);
    void replace(int line, int col, int len, String text);
    List<String> show(Integer start, Integer end);

    boolean isModified();
    void setLoggingEnabled(boolean enabled);
    boolean isLoggingEnabled();

    void undo();
    void redo();

    String getPath();
    void setPath(String path);
}
