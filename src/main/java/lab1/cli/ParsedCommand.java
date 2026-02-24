package lab1.cli;

import java.util.List;

public record ParsedCommand(String name, List<String> args) { }
