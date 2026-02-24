package lab1.workspace;

import java.io.IOException;
import java.nio.file.Path;

public interface WorkspacePersistor {
    void save(WorkspaceMemento memento, Path path) throws IOException;
    WorkspaceMemento load(Path path) throws IOException;
}
