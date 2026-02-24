package lab1.editor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TextBuffer {
    private final List<String> lines = new ArrayList<>();

    public void load(String content) {
        lines.clear();
        if (content == null || content.isEmpty()) {
            return;
        }
        Collections.addAll(lines, content.split("\n", -1));
    }

    public String dump() {
        return String.join("\n", lines);
    }

    public void appendLine(String text) {
        lines.add(text);
    }

    public void insert(int line, int col, String text) {
        if (lines.isEmpty()) {
            // 空文件：仅允许 1:1 插入
            if (line != 1 || col != 1) {
                throw new IllegalArgumentException("空文件只能在1:1位置插入");
            }
            String[] parts = splitPreserveAll(text);
            for (String p : parts) {
                lines.add(p);
            }
            return;
        }

        int idx = line - 1;
        if (!isValidLine(line)) {
            throw new IllegalArgumentException("行号或列号越界");
        }
        String current = lines.get(idx);
        if (!isValidInsertCol(col, current)) {
            throw new IllegalArgumentException("行号或列号越界");
        }

        int insertPos = col - 1;
        String head = current.substring(0, insertPos);
        String tail = current.substring(insertPos);

        String[] parts = splitPreserveAll(text);
        if (parts.length == 1) {
            lines.set(idx, head + parts[0] + tail);
        } else {
            // 多行插入：当前行变为 head + first，随后插入中间行，最后一行 + tail
            lines.set(idx, head + parts[0]);
            int insertIndex = idx + 1;
            for (int i = 1; i < parts.length - 1; i++) {
                lines.add(insertIndex++, parts[i]);
            }
            lines.add(insertIndex, parts[parts.length - 1] + tail);
        }
    }

    public void delete(int line, int col, int len) {
        if (!isValidLine(line) || lines.isEmpty()) {
            throw new IllegalArgumentException("行号或列号越界");
        }
        String current = lines.get(line - 1);
        if (!isValidCol(col, current)) {
            throw new IllegalArgumentException("行号或列号越界");
        }
        int start = col - 1;
        int remaining = current.length() - start;
        if (len > remaining) {
            throw new IllegalArgumentException("删除长度超出行尾");
        }
        String head = current.substring(0, start);
        String tail = current.substring(start + len);
        lines.set(line - 1, head + tail);
    }

    public void replace(int line, int col, int len, String text) {
        if (!isValidLine(line) || lines.isEmpty()) {
            throw new IllegalArgumentException("行号或列号越界");
        }
        String current = lines.get(line - 1);
        if (!isValidCol(col, current)) {
            throw new IllegalArgumentException("行号或列号越界");
        }
        int start = col - 1;
        int remaining = current.length() - start;
        if (len > remaining) {
            throw new IllegalArgumentException("删除长度超出行尾");
        }

        // 先删除，再在相同行位点插入（允许多行文本）
        String head = current.substring(0, start);
        String tail = current.substring(start + len);
        // 替换结果可能跨多行：head + firstLine, middleLines..., lastLine + tail
        String[] parts = splitPreserveAll(text);
        if (parts.length == 1) {
            lines.set(line - 1, head + parts[0] + tail);
        } else {
            // 当前行替换为 head + first
            lines.set(line - 1, head + parts[0]);
            int insertIndex = line; // 插入到当前行之后
            for (int i = 1; i < parts.length - 1; i++) {
                lines.add(insertIndex++, parts[i]);
            }
            lines.add(insertIndex, parts[parts.length - 1] + tail);
        }
    }

    public List<String> slice(int start, int end) {
        int s = Math.max(1, start);
        int e = Math.min(lines.size(), end);
        if (lines.isEmpty()) return List.of();
        if (s > e) return List.of();
        return new ArrayList<>(lines.subList(s - 1, e));
    }

    public int size() {
        return lines.size();
    }

    private static String[] splitPreserveAll(String text) {
        return (text == null ? "" : text).split("\n", -1);
    }

    private boolean isValidLine(int line) {
        return line >= 1 && line <= lines.size();
    }

    private boolean isValidCol(int col, String lineStr) {
        // 可删除/替换的起始列：1..len（无法从 len+1 开始删除）
        int len = lineStr.length();
        return col >= 1 && col <= len;
    }

    private boolean isValidInsertCol(int col, String lineStr) {
        // 可插入的位置：1..len+1
        int len = lineStr.length();
        return col >= 1 && col <= len + 1;
    }
}
