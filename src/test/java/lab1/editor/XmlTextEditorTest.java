package lab1.editor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class XmlTextEditorTest {
    @Test
    public void testAppendChildAndPrintTree() {
        XmlTextEditor ed = new XmlTextEditor("root", "root", true);
        ed.appendChild("book", "book1", "root", null);
        ed.appendChild("title", "title1", "book1", "Everyday Italian");
        List<String> lines = ed.printTree();
        assertTrue(lines.get(0).startsWith("root [id=\"root\""));
        assertTrue(lines.stream().anyMatch(s -> s.contains("title [id=\"title1\"")));
        assertTrue(lines.stream().anyMatch(s -> s.contains("\"Everyday Italian\"")));
    }

    @Test
    public void testInsertBefore() {
        XmlTextEditor ed = new XmlTextEditor("bookstore", "root", false);
        ed.appendChild("book", "book1", "root", null);
        ed.insertBefore("book", "newBook", "book1", "");
        List<String> lines = ed.printTree();
        int idxNew = -1, idxOld = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains("book [id=\"newBook\"")) idxNew = i;
            if (lines.get(i).contains("book [id=\"book1\"")) idxOld = i;
        }
        assertTrue(idxNew != -1 && idxOld != -1 && idxNew < idxOld);
    }

    @Test
    public void testEditIdAndDelete() {
        XmlTextEditor ed = new XmlTextEditor("root", "root", false);
        ed.appendChild("n", "n1", "root", null);
        ed.editId("n1", "n2");
        ed.deleteElement("n2");
        List<String> lines = ed.printTree();
        assertFalse(lines.stream().anyMatch(s -> s.contains("[id=\"n2\"")));
    }

    @Test
    public void testEditTextMixedContentRules() {
        XmlTextEditor ed = new XmlTextEditor("root", "root", false);
        ed.appendChild("a", "a1", "root", null);
        ed.appendChild("b", "b1", "a1", null);
        assertThrows(IllegalArgumentException.class, () -> ed.editText("a1", "text"));
    }
}
