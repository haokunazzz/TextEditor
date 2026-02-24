package lab1.core;

public interface Command {
    CommandResult execute(CommandContext ctx);
}
