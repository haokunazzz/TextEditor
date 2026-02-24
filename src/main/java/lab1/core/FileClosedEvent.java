package lab1.core;

public class FileClosedEvent extends DomainEvent {
    private final String path;
    public FileClosedEvent(String path) { this.path = path; }
    public String getPath() { return path; }
}
