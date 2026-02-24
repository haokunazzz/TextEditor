package lab1.core;

public class FileSavedEvent extends DomainEvent {
    private final String path;
    public FileSavedEvent(String path) { this.path = path; }
    public String getPath() { return path; }
}
