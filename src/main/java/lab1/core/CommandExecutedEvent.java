package lab1.core;

public class CommandExecutedEvent extends DomainEvent {
    private final String rawCommand;
    private final String activeFilePath; // may be null

    public CommandExecutedEvent(String rawCommand, String activeFilePath) {
        this.rawCommand = rawCommand;
        this.activeFilePath = activeFilePath;
    }

    public String getRawCommand() {
        return rawCommand;
    }

    public String getActiveFilePath() {
        return activeFilePath;
    }
}
