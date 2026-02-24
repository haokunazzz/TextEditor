package lab1.core;

import lab1.workspace.Workspace;
import java.util.List;
import java.util.Objects;

public final class CommandContext {
    private final Workspace workspace;
    private final List<String> args;

    public CommandContext(Workspace workspace, List<String> args) {
        this.workspace = Objects.requireNonNull(workspace);
        this.args = args;
    }

    public Workspace getWorkspace() {
        return workspace;
    }

    public List<String> getArgs() {
        return args;
    }
}
