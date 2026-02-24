package lab1.core;

public class FileLoadedEvent extends DomainEvent {
    private final String path;
    public FileLoadedEvent(String path) { this.path = path; }
    public String getPath() { return path; }
}
