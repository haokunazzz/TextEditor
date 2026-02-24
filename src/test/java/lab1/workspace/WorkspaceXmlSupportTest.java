package lab1.workspace;

import lab1.infra.EventBus;
import lab1.editor.XmlEditor;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WorkspaceXmlSupportTest {
    @Test
    public void testInitXmlCreatesRootAndLogging() {
        Workspace ws = new Workspace(new EventBus());
        ws.init("sample.xml", true);
        var ed = ws.getEditor("sample.xml");
        assertTrue(ed instanceof XmlEditor);
        assertTrue(ed.isLoggingEnabled());
    }

    @Test
    public void testLoadXmlCreatesXmlEditor() {
        Workspace ws = new Workspace(new EventBus());
        ws.load("another.xml");
        var ed = ws.getEditor("another.xml");
        assertTrue(ed instanceof XmlEditor);
    }
}
