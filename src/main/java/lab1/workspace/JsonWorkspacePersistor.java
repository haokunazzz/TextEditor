package lab1.workspace;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonWorkspacePersistor implements WorkspacePersistor {
    private final ObjectMapper mapper;

    public JsonWorkspacePersistor() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public void save(WorkspaceMemento memento, Path path) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        mapper.writeValue(path.toFile(), memento);
    }

    @Override
    public WorkspaceMemento load(Path path) throws IOException {
        return mapper.readValue(path.toFile(), WorkspaceMemento.class);
    }
}
