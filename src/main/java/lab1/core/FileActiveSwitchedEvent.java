package lab1.core;

public class FileActiveSwitchedEvent extends DomainEvent {
    private final String fromFile;
    private final String toFile;
    public FileActiveSwitchedEvent(String fromFile, String toFile) {
        this.fromFile = fromFile;
        this.toFile = toFile;
    }
    public String getFromFile() { return fromFile; }
    public String getToFile() { return toFile; }
}
