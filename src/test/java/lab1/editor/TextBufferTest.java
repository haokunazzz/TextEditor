package lab1.editor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class TextBufferTest {

    @Test
    void insert_into_empty_only_1_1_allowed() {
        TextBuffer b = new TextBuffer();
        b.insert(1, 1, "Hello\nWorld");
        assertEquals(2, b.size());
        assertEquals(List.of("Hello", "World"), b.slice(1, 2));

        TextBuffer b2 = new TextBuffer();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> b2.insert(1, 2, "x"));
        assertEquals("空文件只能在1:1位置插入", ex.getMessage());
    }

    @Test
    void insert_middle_of_line_and_end() {
        TextBuffer b = new TextBuffer();
        b.load("abcdef");
        b.insert(1, 4, "XYZ");
        assertEquals(List.of("abcXYZdef"), b.slice(1, 1));

        b.insert(1, 10, "!"); // at end (len+1 == 10)
        assertEquals(List.of("abcXYZdef!"), b.slice(1, 1));
    }

    @Test
    void delete_within_line_only() {
        TextBuffer b = new TextBuffer();
        b.load("Hello world");
        b.delete(1, 7, 5);
        // 删除 "world" 后，尾部空格保留（规范未要求自动去空格）
        assertEquals(List.of("Hello "), b.slice(1, 1));

        TextBuffer b2 = new TextBuffer();
        b2.load("Hello world");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> b2.delete(1, 7, 10));
        assertEquals("删除长度超出行尾", ex.getMessage());
    }

    @Test
    void replace_equals_delete_plus_insert() {
        TextBuffer b = new TextBuffer();
        b.load("fast fox");
        b.replace(1, 1, 4, "slow");
        assertEquals(List.of("slow fox"), b.slice(1, 1));
    }

    @Test
    void out_of_range_line_or_col() {
        TextBuffer b = new TextBuffer();
        b.load("abc\nxyz");
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> b.insert(3, 1, "t"));
        assertEquals("行号或列号越界", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> b.insert(1, 100, "t"));
        assertEquals("行号或列号越界", ex2.getMessage());

        IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class,
                () -> b.delete(2, 100, 1));
        assertEquals("行号或列号越界", ex3.getMessage());
    }
}
