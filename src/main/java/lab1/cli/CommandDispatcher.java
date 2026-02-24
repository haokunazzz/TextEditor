package lab1.cli;

import lab1.core.Command;
import lab1.core.CommandContext;
import lab1.core.CommandResult;
import lab1.workspace.Workspace;

import java.util.HashMap;
import java.util.Map;

public class CommandDispatcher {
    private final Map<String, Command> registry = new HashMap<>();

    public void register(String name, Command command) {
        registry.put(name, command);
    }

    public CommandResult dispatch(ParsedCommand pc, Workspace ws) {
        Command cmd = registry.get(pc.name());
        if (cmd == null) {
            return CommandResult.error("未知命令: " + pc.name());
        }
        return cmd.execute(new CommandContext(ws, pc.args()));
    }
}
