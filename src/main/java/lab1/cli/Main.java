package lab1.cli;

import lab1.commands.ShowCommand;
import lab1.commands.InitCommand;
import lab1.commands.AppendCommand;
import lab1.commands.InsertCommand;
import lab1.commands.DeleteCommand;
import lab1.commands.ReplaceCommand;
import lab1.commands.UndoCommand;
import lab1.commands.RedoCommand;
import lab1.commands.LoadCommand;
import lab1.commands.SaveCommand;
import lab1.commands.EditCommand;
import lab1.commands.CloseCommand;
import lab1.commands.EditorListCommand;
import lab1.commands.DirTreeCommand;
import lab1.core.CommandResult;
import lab1.infra.EventBus;
import lab1.infra.LogObserver;
import lab1.core.CommandExecutedEvent;
import lab1.workspace.Workspace;
import lab1.workspace.JsonWorkspacePersistor;
import lab1.workspace.WorkspaceMemento;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception {
        EventBus bus = new EventBus();
        Workspace ws = new Workspace(bus);
        // 会话开始事件
        bus.publish(new lab1.core.SessionStartedEvent());
        // wire logging observer
        LogObserver logObserver = new LogObserver(ws);
        bus.subscribe(CommandExecutedEvent.class, logObserver::onCommandExecuted);
        bus.subscribe(lab1.core.FileSavedEvent.class, logObserver::onFileSaved);
        bus.subscribe(lab1.core.FileLoadedEvent.class, logObserver::onFileLoaded);
        bus.subscribe(lab1.core.FileClosedEvent.class, logObserver::onFileClosed);
        JsonWorkspacePersistor persistor = new JsonWorkspacePersistor();
        Path wsState = Paths.get(".editor_workspace");
        try {
            if (Files.exists(wsState)) {
                WorkspaceMemento m = persistor.load(wsState);
                ws.restore(m);
            }
        } catch (Exception ex) {
            System.out.println("恢复工作区失败: " + ex.getMessage());
        }
        CommandParser parser = new CommandParser();
        CommandDispatcher dispatcher = new CommandDispatcher();
        dispatcher.register("init", new InitCommand());
        dispatcher.register("load", new LoadCommand());
        dispatcher.register("save", new SaveCommand());
        dispatcher.register("edit", new EditCommand());
        dispatcher.register("close", new CloseCommand());
        dispatcher.register("editor-list", new EditorListCommand());
        dispatcher.register("dir-tree", new DirTreeCommand());
        dispatcher.register("show", new ShowCommand());
        dispatcher.register("log-on", new lab1.commands.LogOnCommand());
        dispatcher.register("log-off", new lab1.commands.LogOffCommand());
        dispatcher.register("log-show", new lab1.commands.LogShowCommand());
        dispatcher.register("append", new AppendCommand());
        dispatcher.register("insert", new InsertCommand());
        dispatcher.register("delete", new DeleteCommand());
        dispatcher.register("replace", new ReplaceCommand());
        dispatcher.register("undo", new UndoCommand());
        dispatcher.register("redo", new RedoCommand());
        dispatcher.register("spell-check", new lab1.commands.SpellCheckCommand());
        // Lab2 XML commands
        dispatcher.register("insert-before", new lab1.commands.InsertBeforeCommand());
        dispatcher.register("append-child", new lab1.commands.AppendChildCommand());
        dispatcher.register("edit-id", new lab1.commands.EditIdCommand());
        dispatcher.register("edit-text", new lab1.commands.EditTextCommand());
        dispatcher.register("delete-element", new lab1.commands.DeleteElementCommand());
        dispatcher.register("xml-tree", new lab1.commands.XmlTreeCommand());

        System.out.println("Editor CLI (type 'exit' to quit)");
        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.equals("exit")) {
                    // 退出前逐一提示保存未保存的文件
                    try {
                        for (var info : ws.listEditors()) {
                            if (info.modified()) {
                                System.out.printf("%s 有未保存更改，是否保存? (y/n): ", info.path());
                                String ans = br.readLine();
                                if (ans != null && (ans.equalsIgnoreCase("y") || ans.equalsIgnoreCase("yes"))) {
                                    try {
                                        // 保存指定文件
                                        new SaveCommand().execute(new lab1.core.CommandContext(ws, java.util.List.of(info.path())));
                                    } catch (Exception e) {
                                        System.out.println("保存失败: " + e.getMessage());
                                    }
                                }
                            }
                        }
                        // 持久化工作区状态
                        try {
                            persistor.save(ws.toMemento(), wsState);
                        } catch (Exception ex) {
                            System.out.println("保存工作区失败: " + ex.getMessage());
                        }
                    } catch (Exception ignored) {}
                    break;
                }
                if (line.isBlank()) continue;
                try {
                    ParsedCommand pc = parser.parse(line);
                    CommandResult r = dispatcher.dispatch(pc, ws);
                    if (r.isSuccess()) {
                        String activePath = ws.getActiveEditor() == null ? null : ws.getActiveEditor().getPath();
                        bus.publish(new lab1.core.CommandExecutedEvent(line, activePath));
                    }
                    r.getMessage().ifPresent(System.out::print);
                } catch (Exception ex) {
                    System.out.println(ex.getMessage());
                }
            }
        }
    }
}
