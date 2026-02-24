package lab1.workspace;

import lab1.editor.Editor;
import lab1.editor.TextEditor;
import lab1.editor.XmlTextEditor;
import lab1.infra.DirTreePrinter;
import lab1.infra.EventBus;
import lab1.infra.FileSystem;
import lab1.infra.Statistics;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Deque;

import java.io.IOException;
import java.time.Instant;

public class Workspace {
    private final Map<String, Editor> editors = new LinkedHashMap<>();
    private final EventBus eventBus;
    private final DirTreePrinter treePrinter = new DirTreePrinter();
    private String active;
    private final Deque<String> mru = new ArrayDeque<>();
    private final String sessionStartedAt = Instant.now().toString();

    public Workspace(EventBus eventBus) {
        this.eventBus = eventBus;
        try { Statistics.getInstance().wire(eventBus); } catch (Exception ignored) {}
    }

    public void load(String file) {
        Editor ed = editors.get(file);
        if (ed == null) {
            Path p = Paths.get(file);
            if (file.endsWith(".xml")) {
                boolean logging = false;
                try {
                    if (FileSystem.exists(p)) {
                        String content = FileSystem.readUtf8(p);
                        logging = content.contains("log=\"true\"");
                    }
                } catch (IOException ignored) {}
                ed = new XmlTextEditor("root", "root", logging);
                ed.setPath(file);
            } else {
                ed = new TextEditor();
                ed.setPath(file);
                try {
                    if (FileSystem.exists(p)) {
                        String content = FileSystem.readUtf8(p);
                        ((TextEditor) ed).getBuffer().load(content);
                        // 首行 # log 自动启用
                        if (content.startsWith("# log\n") || content.equals("# log") ) {
                            ed.setLoggingEnabled(true);
                        }
                        ((TextEditor) ed).setModified(false);
                    } else {
                        // 不存在：创建新缓冲，标记已修改
                        ((TextEditor) ed).setModified(true);
                    }
                } catch (IOException e) {
                    // 读取失败则仍创建空缓冲但保持 modified=true
                    ((TextEditor) ed).setModified(true);
                }
            }
            editors.put(file, ed);
        }
        setActive(file);
        // 发布文件加载事件
        try { eventBus.publish(new lab1.core.FileLoadedEvent(file)); } catch (Exception ignored) {}
    }

    public void save(String target) throws IOException {
        if (target == null) {
            if (active == null) return;
            saveOne(active);
        } else if ("all".equals(target)) {
            for (String f : editors.keySet()) saveOne(f);
        } else {
            if (!editors.containsKey(target)) return;
            saveOne(target);
        }
    }

    public void saveAll() {
        for (String f : editors.keySet()) {
            try { saveOne(f); } catch (IOException ignored) {}
        }
    }

    public void init(String file, boolean withLog) {
        Editor ed;
        if (file.endsWith(".xml")) {
            XmlTextEditor xe = new XmlTextEditor("root", "root", withLog);
            xe.setPath(file);
            ed = xe;
        } else {
            TextEditor te = new TextEditor();
            te.setPath(file);
            te.setModified(true);
            if (withLog) {
                te.getBuffer().load("# log");
                te.setLoggingEnabled(true);
            }
            ed = te;
        }
        editors.put(file, ed);
        setActive(file);
    }

    public void close(String file) {
        editors.remove(file);
        mru.remove(file);
        if (file.equals(active)) {
            active = mru.stream().filter(editors::containsKey).findFirst().orElse(null);
        }
        try { eventBus.publish(new lab1.core.FileClosedEvent(file)); } catch (Exception ignored) {}
    }

    public void edit(String file) {
        if (editors.containsKey(file)) setActive(file);
    }

    public List<EditorInfo> listEditors() {
        List<EditorInfo> out = new ArrayList<>();
        for (var e : editors.entrySet()) {
            Editor ed = e.getValue();
            out.add(new EditorInfo(e.getKey(), e.getKey().equals(active), ed.isModified()));
        }
        return out;
    }

    public void undo() {
        var ed = getActiveEditor();
        if (ed != null) ed.undo();
    }

    public void redo() {
        var ed = getActiveEditor();
        if (ed != null) ed.redo();
    }

    public String dirTree(Path path) throws Exception {
        return treePrinter.print(path);
    }

    public void exit() {
        // placeholder: persist state, prompt unsaved, etc.
    }

    public Editor getActiveEditor() {
        return active == null ? null : editors.get(active);
    }

    public lab1.editor.Editor getEditor(String path) {
        return editors.get(path);
    }

    public boolean setLogging(String file, boolean enabled) {
        Editor ed = editors.get(file);
        if (ed == null) return false;
        ed.setLoggingEnabled(enabled);
        return true;
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    private void setActive(String file) {
        String prev = active;
        active = file;
        mru.remove(file);
        mru.addFirst(file);
        try { eventBus.publish(new lab1.core.FileActiveSwitchedEvent(prev, file)); } catch (Exception ignored) {}
    }

    private void saveOne(String file) throws IOException {
        Editor ed = editors.get(file);
        if (ed == null) return;
        Path p = Paths.get(file);
        if (ed instanceof lab1.editor.TextEditor) {
            FileSystem.writeUtf8(p, ((TextEditor) ed).getBuffer().dump());
            ((TextEditor) ed).setModified(false);
        } else if (ed instanceof lab1.editor.XmlTextEditor) {
            lab1.editor.XmlTextEditor xe = (lab1.editor.XmlTextEditor) ed;
            String xml = xe.toXmlString();
            FileSystem.writeUtf8(p, xml);
            xe.setModified(false);
        } else {
            // 其他编辑器类型：不支持保存
            return;
        }
        try { eventBus.publish(new lab1.core.FileSavedEvent(file)); } catch (Exception ignored) {}
    }

    public WorkspaceMemento toMemento() {
        List<FileState> list = new ArrayList<>();
        for (var e : editors.entrySet()) {
            Editor ed = e.getValue();
            list.add(new FileState(e.getKey(), ed.isModified(), ed.isLoggingEnabled()));
        }
        return new WorkspaceMemento(1, list, active, sessionStartedAt);
    }

    public void restore(WorkspaceMemento memento) {
        if (memento == null) return;
        // reopen files
        if (memento.opened() != null) {
            for (FileState fs : memento.opened()) {
                try {
                    load(fs.path());
                    Editor ed = editors.get(fs.path());
                    if (ed != null) {
                        ed.setLoggingEnabled(fs.logging());
                        try {
                            ((TextEditor) ed).setModified(fs.modified());
                        } catch (ClassCastException ignored) { }
                    }
                } catch (Exception ignored) {
                }
            }
        }
        if (memento.active() != null && editors.containsKey(memento.active())) {
            setActive(memento.active());
        }
    }
}
