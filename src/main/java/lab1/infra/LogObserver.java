package lab1.infra;

import lab1.core.CommandExecutedEvent;
import lab1.core.FileSavedEvent;
import lab1.core.FileLoadedEvent;
import lab1.core.FileClosedEvent;
import lab1.editor.Editor;
import lab1.workspace.Workspace;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.CREATE;

public class LogObserver {
    private final Workspace workspace;
    private final Set<Path> sessionHeaderWritten = ConcurrentHashMap.newKeySet();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd HH:mm:ss");

    public LogObserver(Workspace workspace) {
        this.workspace = workspace;
    }

    public void onCommandExecuted(CommandExecutedEvent event) {
        String file = event.getActiveFilePath();
        if (file == null) return;
        var ed = workspace.getActiveEditor();
        if (ed == null || !file.equals(ed.getPath()) || !ed.isLoggingEnabled()) return;
        // 对 save 命令改为依赖 FileSavedEvent 逐文件记录，避免重复
        if (event.getRawCommand().startsWith("save")) return;
        Path logPath = toLogPath(Paths.get(file));
        try {
            ensureSessionHeader(logPath);
            String line = fmt.format(LocalDateTime.now()) + " " + event.getRawCommand() + System.lineSeparator();
            if (logPath.getParent() != null) Files.createDirectories(logPath.getParent());
            Files.writeString(logPath, line, StandardCharsets.UTF_8, CREATE, APPEND);
        } catch (IOException ioe) {
            System.out.println("日志写入失败: " + ioe.getMessage());
        }
    }

    public void onFileSaved(FileSavedEvent event) {
        String file = event.getPath();
        Editor ed = workspace.getEditor(file);
        if (ed == null || !ed.isLoggingEnabled()) return;
        Path logPath = toLogPath(Paths.get(file));
        try {
            ensureSessionHeader(logPath);
            String line = fmt.format(LocalDateTime.now()) + " save" + System.lineSeparator();
            if (logPath.getParent() != null) Files.createDirectories(logPath.getParent());
            Files.writeString(logPath, line, StandardCharsets.UTF_8, CREATE, APPEND);
        } catch (IOException ioe) {
            System.out.println("日志写入失败: " + ioe.getMessage());
        }
    }

    public void onFileLoaded(FileLoadedEvent event) {
        // 加载事件目前无需单独记录（命令行已有），保留扩展点
    }

    public void onFileClosed(FileClosedEvent event) {
        // 关闭事件同上，可选扩展
    }

    // 适配器已移除，后续可考虑在 EditorInfo 中加入 logging 状态便于列表展示。

    private void ensureSessionHeader(Path logPath) throws IOException {
        if (sessionHeaderWritten.add(logPath)) {
            String header = "session start at " + fmt.format(LocalDateTime.now()) + System.lineSeparator();
            if (logPath.getParent() != null) Files.createDirectories(logPath.getParent());
            Files.writeString(logPath, header, StandardCharsets.UTF_8, CREATE, APPEND);
        }
    }

    private static Path toLogPath(Path filePath) {
        Path parent = filePath.getParent();
        String fname = filePath.getFileName().toString();
        String logName = "." + fname + ".log";
        return parent == null ? Paths.get(logName) : parent.resolve(logName);
    }
}
