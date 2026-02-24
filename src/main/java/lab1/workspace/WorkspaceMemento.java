package lab1.workspace;

import java.util.List;

public record WorkspaceMemento(int version, List<FileState> opened, String active, String sessionStartedAt) { }
