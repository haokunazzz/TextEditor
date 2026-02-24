# 文本编辑器架构设计文档

---

## 1 基本信息

版本：v1.0  |  语言：Java 17  |  构建：Maven  |  文件编码：UTF-8

本设计文档覆盖模块划分、依赖关系、关键模式、持久化格式与运行/测试说明。

---

## 2.1 系统架构

### 模块划分

```mermaid
flowchart LR
  subgraph CLI
    REPL[cli-repl]
    PARSER[command-parser]
  end

  subgraph EDITOR
    TEDITOR[TextEditor]
    TBUFFER[TextBuffer]
    UNDOMGR[UndoRedoManager]
  end

  subgraph WORKSPACE
    WSP[Workspace]
    MEMENTO[WorkspaceMemento]
    PERSIST[JsonWorkspacePersistor]
    MRU[Deque]
  end

  subgraph INFRA
    BUS[EventBus]
    LOG[LogObserver]
    FS[FileSystem]
    TREE[DirTreePrinter]
  end

  REPL --> PARSER --> WSP
  WSP --> TEDITOR --> TBUFFER
  TEDITOR --> UNDOMGR
  WSP <---> BUS
  BUS --> LOG
  WSP --> PERSIST
  WSP --> MRU
  WSP --> FS
  REPL --> TREE
```

- cli-repl：命令行交互循环，读取用户输入，显示输出。
- command-parser：解析用户命令字符串为结构化 `CommandSpec`。
- Workspace：协调多文件会话状态，承载命令入口，管理活动文件与 MRU。
- TextEditor：单一文本文件的编辑器，封装 `TextBuffer` 与 `Undo/Redo`。
- TextBuffer：按行存储/修改文本（`List<String>`），提供行/列校验与编辑原语。
- UndoRedoManager：每个 Editor 独立的撤销/重做栈，存储 `UndoableCommand`。
- EventBus：发布命令/文件等事件，供日志等观察者订阅。
- LogObserver：按文件写入 `.filename.log`，管理“session start at …”。
- WorkspacePersistor：基于 Memento 将工作区状态保存/恢复至 `.editor_workspace`。
- JsonWorkspacePersistor：基于 Memento 将工作区状态保存/恢复至 `.editor_workspace`（JSON）。
- FileSystem：统一文件读写（UTF-8）、存在性、路径解析。
- DirTreePrinter：目录树 ASCII 绘制（`dir-tree` 命令）。
- MRU：最近使用文件追踪（在 Workspace 内以 Deque 维护）。

### 依赖关系与边界

- CLI 仅依赖 Parser 与 Workspace（解耦执行与表示）。
- Workspace 聚合 Editor，并通过 EventBus 对外发布事件；不感知日志实现细节。
- TextEditor 只关心文本与命令；不触碰持久化/日志。
- 持久化仅保存会话可恢复状态（打开文件/活动文件/modified/log开关），不保存历史栈。
- 日志通过 Observer 被动接收事件，失败只告警不影响主流程。

```mermaid
flowchart LR
  CLI --> PARSER
  CLI --> WSP
  WSP --> EDITOR
  EDITOR --> BUFFER
  WSP --> BUS
  BUS --> LOG
  WSP --> PERSIST
```

---

## 2.2 核心设计

### 关键接口与类（概要）

#### 1. Workspace & Persistence

```mermaid
classDiagram
  class Workspace {
    +load(path:String)
    +save(target:String|all)
    +init(path:String, withLog:boolean)
    +close(path:String?)
    +edit(path:String)
    +listEditors(): List<EditorInfo>
    +undo()
    +redo()
    +dirTree(path:String?) : String
    +getActiveEditor(): Editor
    +toMemento(): WorkspaceMemento
    +restore(m:WorkspaceMemento)
  }
  class WorkspaceMemento {
    +opened: List<FileState>
    +active: String
    +sessionStartedAt: String
  }
  class FileState {+path:String +modified:boolean +logging:boolean}
  class JsonWorkspacePersistor {+save(m, path) +load(path):WorkspaceMemento}
  Workspace "1" *-- "many" FileState
  Workspace --> WorkspaceMemento
  JsonWorkspacePersistor --> WorkspaceMemento
```

#### 2. Editor & Buffer

```mermaid
classDiagram
  class Editor {
    <<interface>>
    +append(text:String)
    +insert(line:int,col:int,text:String)
    +delete(line:int,col:int,len:int)
    +replace(line:int,col:int,len:int,text:String)
    +show(start:int?,end:int?): List<String>
    +undo(); +redo();
    +isModified(): boolean
    +setLoggingEnabled(boolean)
    +isLoggingEnabled(): boolean
    +getPath(): String
  }
  class TextEditor {
    -buffer: TextBuffer
    -undoMgr: UndoRedoManager
    -modified: boolean
    -loggingEnabled: boolean
  }
  class TextBuffer {
    -lines: List<String>
    +load(content:String)
    +dump(): String
    +appendLine(text:String)
    +insert(line:int,col:int,text:String)
    +delete(line:int,col:int,len:int)
    +replace(line:int,col:int,len:int,text:String)
    +slice(start:int,end:int): List<String>
    +size(): int
  }
  Editor <|.. TextEditor
  TextEditor *-- TextBuffer
  TextEditor *-- UndoRedoManager
```

#### 3. Commands & Undo/Redo

```mermaid
classDiagram
  class Command {<<interface>> +execute(ctx:CommandContext):CommandResult}
  class UndoableCommand {<<interface>> +do(editor:TextEditor) +undo(editor:TextEditor)}
  class UndoRedoManager {
    -undoStack: Deque<UndoableCommand>
    -redoStack: Deque<UndoableCommand>
    +apply(cmd:UndoableCommand)
    +undo()
    +redo()
  }
  UndoRedoManager --> UndoableCommand
```

#### 4. Events & Logging

```mermaid
classDiagram
  class DomainEvent {+getOccurredAt():Instant +type():String}
  class CommandExecutedEvent {+rawCommand:String +activeFilePath:String}
  class FileLoadedEvent {+path:String}
  class FileSavedEvent {+path:String}
  class FileClosedEvent {+path:String}
  class SessionStartedEvent {}
  class EventBus {+publish(event:DomainEvent) +subscribe(type,handler)}
  class LogObserver {
    -sessionHeaderWritten:Set<Path>
    +onCommandExecuted(e:CommandExecutedEvent)
    +onFileSaved(e:FileSavedEvent)
  }
  DomainEvent <|-- CommandExecutedEvent
  DomainEvent <|-- FileLoadedEvent
  DomainEvent <|-- FileSavedEvent
  DomainEvent <|-- FileClosedEvent
  DomainEvent <|-- SessionStartedEvent
  EventBus --> DomainEvent
  LogObserver --> CommandExecutedEvent
  LogObserver --> FileSavedEvent
```

#### 5. Infrastructure (File & Tree)

```mermaid
classDiagram
  class FileSystem {+exists(p:Path):boolean +readUtf8(p:Path):String +writeUtf8(p:Path,content:String)}
  class DirTreePrinter {+print(root:Path):String}
```

关键值对象：

- `EditorInfo`：用于 `editor-list` 展示（活动/修改状态）。
- `FileState`：`{ path:String, modified:boolean, logging:boolean }`。
- `DomainEvent`：`CommandExecuted`, `FileLoaded`, `FileSaved` 等。

### 设计模式应用

- 命令模式（Command）：把每个变更操作建模为 `UndoableCommand`，支持 `do/undo`，进入 Editor 的撤销栈。
- 备忘录模式（Memento）：`WorkspaceMemento` 抽取可持久状态；`UndoRedo` 历史不入备忘录。
- 观察者模式（Observer）：`EventBus` + `LogObserver` 实现日志订阅；日志失败仅告警。

### 命令与解析

- 解析规范：
  - 命令区分大小写；文本参数使用双引号包裹（文本内部不含双引号）。
  - `line:col` 从 1 开始；`show [start:end]` 两端包含；缺省显示全文。
- 非变更命令（`show`, `dir-tree`, `editor-list`, `log-show`）不进入撤销栈。
- 新变更命令成功执行后清空 `redo` 栈。

### 时序示例

Append 流程：

```mermaid
sequenceDiagram
  participant CLI
  participant Parser
  participant WSP as Workspace
  participant E as TextEditor
  participant BUS as EventBus

  CLI->>Parser: "append \"text\""
  Parser->>WSP: CommandSpec(Append)
  WSP->>E: apply(AppendCommand)
  E->>E: do(), modified=true, redo cleared
  WSP->>BUS: publish(CommandExecuted)
  BUS->>LOG: onCommandExecuted -> write timestamp
  WSP-->>CLI: OK
```

Undo 流程：

```mermaid
sequenceDiagram
  participant CLI
  participant WSP as Workspace
  participant E as TextEditor
  participant BUS as EventBus

  CLI->>WSP: undo
  WSP->>E: undo()
  E->>E: pop undo, call undo(), push to redo
  WSP->>BUS: publish(CommandExecuted:undo)
  WSP-->>CLI: OK
```

Load 流程（含 # log 自动启用）：

```mermaid
sequenceDiagram
  participant WSP as Workspace
  participant FS as FileSystem
  participant E as TextEditor
  participant BUS as EventBus
  participant LOG as LogObserver

  WSP->>FS: read(path, UTF-8)
  FS-->>WSP: content
  WSP->>E: new TextEditor(content)
  alt content first line == "# log"
    WSP->>E: setLoggingEnabled(true)
  end
  WSP->>BUS: publish(FileLoaded)
  BUS->>LOG: (no write yet)
```

Save 流程（含事件驱动日志）：

```mermaid
sequenceDiagram
  participant CLI
  participant WSP as Workspace
  participant FS as FileSystem
  participant BUS as EventBus
  participant LOG as LogObserver

  CLI->>WSP: save | save all
  loop for each target file
    WSP->>FS: writeUtf8(file, content)
    FS-->>WSP: OK
    WSP->>BUS: publish(FileSaved)
    BUS->>LOG: onFileSaved -> write "save" line
  end
  WSP-->>CLI: OK
```

### 工作区持久化

- 文件：`.editor_workspace`，位于程序工作目录。
- 格式：JSON（UTF-8），不包含 undo/redo 历史。

示例：

```json
{
  "version": 1,
  "opened": [
    { "path": "C:/work/lab.txt", "modified": false, "logging": true },
    { "path": "C:/work/todo.txt", "modified": true,  "logging": false }
  ],
  "active": "C:/work/lab.txt",
  "sessionStartedAt": "2025-11-17T09:41:33"
}
```

---

## 2.3 运行说明

- 语言/版本：Java 17
- 构建工具：Maven 3.9+
- 字符集：确保通过 `UTF_8` 读写文件
- 第三方依赖：
  - `com.fasterxml.jackson.core:jackson-databind`（持久化 JSON）
  - `org.junit.jupiter:junit-jupiter`（测试）

运行命令：

```powershell
# 构建
mvn -q -DskipTests=true clean package

# 运行（Windows PowerShell，按需替换本地 maven 仓库路径版本号）
java -cp target/classes;"%USERPROFILE%\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.17.2\jackson-databind-2.17.2.jar";"%USERPROFILE%\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.17.2\jackson-annotations-2.17.2.jar";"%USERPROFILE%\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.17.2\jackson-core-2.17.2.jar" lab1.cli.Main

# 或（若已配置 exec 插件）
mvn -q -DskipTests=true exec:java -Dexec.mainClass=lab1.cli.Main

# 运行测试
mvn -q -DtrimStackTrace=false test
```

- Windows 控制台建议启用 UTF-8：`[系统设置] -> 语言 -> 管理语言设置 -> 更改系统区域设置 -> Beta: 使用 Unicode UTF-8` 或使用 Windows Terminal。

---

## 2.4 测试文档（策略与用例）

### 测试分层

- Parser 层：
  - 引号文本解析；`line:col` 解析；可选参数缺省处理；非法命令报错。
- Buffer 层：
  - 空文件仅允许 `1:1` 插入；越界行/列；不允许跨行删除；`replace = delete+insert` 等价验证；`\n` 拆行。
- Editor 层：
  - `modified` 标记与清除规则（save 后清除）；`show` 范围边界；四个编辑命令的正反向用例。
- Undo/Redo：
  - 仅变更命令入栈；新变更清空 redo；多步撤销/重做一致性。
- Workspace 层：
  - `load/init/save/edit/close/editor-list` 行为；未保存提示分支（y/n）；MRU 切换正确。
- 持久化：
  - `.editor_workspace` 保存/恢复；不恢复历史栈；logging 状态保持。
- 日志：
  - `# log` 自动启用；`log-on/off/show`；每次启动首次写入 `session start at <yyyyMMdd HH:mm:ss>`；`save` 由 `FileSavedEvent` 逐文件记录；失败只警告。
- 目录树：
  - 指定/默认路径；深度/宽度较大目录的性能；树形字符正确。
- 退出：
  - 未保存逐一提示并按用户选择行为；最终写入工作区状态。

### 示例用例（节选）

- `insert` 空文件 `1:1` 成功，`1:2` 失败（"空文件只能在1:1位置插入"）。
- `delete` 跨行长度拒绝（"删除长度超出行尾"）。
- `replace` 等价于 `delete`+`insert`，撤销应恢复原文。
- `save all` 清除全部 modified；不可写路径报错但不中断其他文件保存。
- `log-on` 后追加与保存均落日志；`log-off` 后停止落日志但历史保留。

### 覆盖状态

- 已包含 Parser/Buffer/编辑命令/Workspace/目录树/日志/事件/持久化的核心用例。
- 18 条命令均有正向路径验证；部分边界用例已覆盖（越界/无活动文件等）。

---

## 3. 约束与权衡

- 性能：以可读性优先；`List<String>` 适合课程规模文件；不做超大文件分块优化。
- 并发：单线程命令模型。
- 跨平台：路径统一交给 `FileSystem` 处理；编码固定 UTF-8。

---

## 4. 术语与消息规范

- 行号/列号：从 1 开始计数；错误信息使用中文并与题面一致（如“行号或列号越界”）。
- 日志时间戳：`yyyyMMdd HH:mm:ss`。
- 工作区文件：`.editor_workspace`（JSON, UTF-8）。

---

## 5. 后续扩展

- Lab2：引入 XML 编辑器（策略模式/多态 Editor），命令复用，日志复用。
- Editor 装饰器：统计编辑时长、空白修正、可视化差异导出等。
