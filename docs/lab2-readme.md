# Lab2 架构设计文档

本文件覆盖 Lab2 新增/修改的内容，基于 Lab1 的已有架构增量设计与实现说明。

---

## 系统架构（模块 + 依赖）

- `editor/XmlEditor`（接口）与 `editor/XmlTextEditor`（实现）：提供基于元素 id 的 XML 编辑能力（插入、追加子元素、改 id、改文本、删除、树形打印）。
- `editor/XmlDom`：轻量级 DOM 表示与唯一 id 索引、根元素保护、禁止混合内容校验、树形打印。
- `infra/Statistics`：会话内编辑时长统计，订阅事件总线（文件加载/关闭/活动切换），对 `editor-list` 输出提供格式化时长。
- `infra/SpellChecker`（接口）与 `infra/SimpleSpellChecker`（占位适配器）：文本全量检查、XML 仅文本节点检查。
- `commands/*`（新增/修改）：
  - 新增：`InsertBeforeCommand`、`AppendChildCommand`、`EditIdCommand`、`EditTextCommand`、`DeleteElementCommand`、`XmlTreeCommand`、`SpellCheckCommand`。
- `workspace/Workspace`（增量）：
  - `init/load` 对 `.xml` 使用 `XmlTextEditor`；`with-log` 映射到根属性 `log="true"`。
  - `saveOne` 根据编辑器类型保存：文本写入 `TextBuffer.dump()`；XML 写入 `XmlTextEditor.toXmlString()` 并重置修改标记。
  - 发布 `FileActiveSwitchedEvent` 以便统计模块累计时长。
- `infra/EventBus`：维持事件订阅/发布机制。

- 关键依赖关系：
  - `Workspace` -> `EventBus`（事件发布）
  - `Statistics` -> `EventBus`（事件订阅）
  - `SpellCheckCommand` -> `SpellChecker`（依赖倒置，适配器可替换）
  - `XmlTextEditor` -> `XmlDom`（存储与校验）
  - `EditorListCommand` -> `Statistics`（时长获取与格式化）

---

## 核心设计（模式说明）

- Command 模式：
  - 所有命令实现统一的 `Command` 接口，通过 `CommandDispatcher` 注册与分发。
  - Lab2 新增命令按职责单一实现，参数解析沿用 `CommandParser`（支持双引号文本）。

- Composite + 索引：
  - `XmlDom` 用树结构描述 XML，节点持有 `children` 与 `parent` 引用；同时维护 `id -> Node` 哈希索引，保证唯一性与快速定位。
  - 规则校验：根元素保护、唯一 id、禁止混合内容（文本与子元素不可共存）。

- Adapter（第三方依赖隔离）：
  - `SpellChecker` 为抽象接口，`SimpleSpellChecker` 为占位实现；未来可替换为 LanguageTool 等真实库的适配器。
  - 文本检查：逐行扫描，输出“行/列 + 错词 + 建议”。
  - XML 检查：仅针对文本节点（不检查标签/属性），以元素 id 标识位置。

  - `Statistics` 订阅 `FileLoadedEvent`、`FileClosedEvent`、`FileActiveSwitchedEvent`，在文件成为活动文件时开始计时；切换/关闭时累积与停止。
  - `Workspace.setActive` 发布切换事件；`load/close` 发布相应事件。

  - `EditorListCommand` 在原有列表输出中叠加时长信息；支持两种展示格式（默认与 `v2`）。

- Undo/Redo（快照式）：
  - 文本沿用 `UndoRedoManager`。
  - XML 采用轻量快照栈（保存前后序列化字符串）实现撤销/重做，满足实验需求。

---

## 运行说明（依赖、命令、测试方法）

- 运行环境：
  - JDK 17，Maven 构建。

- 启动 CLI：
  
  ```powershell
  d:; cd "d:\code\SoftwareDesign"
  mvn -q -Dexec.cleanupDaemonThreads=false -Dexec.classpathScope=test -Dexec.mainClass="lab1.cli.Main" -Dexec.executable=java exec:exec
  ```

- Lab2 命令速查：
  - 工作区：
    - `init <text|xml> <file> [with-log]`（兼容 `init <file> [with-log]`）
  - XML 编辑：
    - `insert-before <tag> <newId> <targetId> ["text"]`
    - `append-child <tag> <newId> <parentId> ["text"]`
    - `edit-id <oldId> <newId>`
    - `edit-text <elementId> "text"`
    - `delete-element <elementId>`
    - `xml-tree`
    - `spell-check [file]`（默认对活动文件；文本全量、XML 仅文本节点）

- 规则与提示：
  - XML 根元素固定存在，id 不可修改/删除；所有元素 id 唯一；禁止混合内容（有子元素时不可设置文本）。
  - 开启日志：XML 根加 `log="true"`；文本文件首行 `# log`。

- 自动化测试：
  
  ```powershell
  d:; cd "d:\code\SoftwareDesign"
  mvn -q -DskipITs test
  ```
  
  - 主要测试类：
    - `lab1.editor.XmlTextEditorTest`：XML 基础操作与规则测试。
    - `lab1.workspace.WorkspaceXmlSupportTest`：工作区对 XML 的加载与初始化支持。
    - `lab1.commands.XmlCommandsTest`：XML 命令端到端验证。
    - `lab1.commands.SpellCheckCommandTest`：文本与 XML 的拼写检查。
    - `lab1.infra.StatisticsTest`：事件驱动的时长累计基础验证。
    - `lab1.commands.EditorListFormatsTest`：两种 `editor-list` 输出格式验证。

---

## 测试文档（用例 + 结果）

- 典型用例脚本（CLI 交互）：
  
  ```text
  init text note.txt
  init xml doc.xml with-log
  editor-list
  append-child book book1 root
  append-child title title1 book1 "Everyday Italian"
  insert-before book newBook book1 ""
  edit-id title1 titleMain
  edit-text titleMain "Itallian"
  xml-tree
  delete-element newBook
  xml-tree
  editor-list
  editor-list v2
  edit note.txt
  append "recieve occured"
  spell-check
  edit doc.xml
  spell-check
  exit
  ```

- 预期结果要点：
  - `doc.xml` 根元素含 `log="true"`；树形输出结构与编辑操作一致；删除 `newBook` 后树更新正确。
  - `editor-list` 时长递增，默认与 `v2` 两种格式正确展示当前文件标记与修改状态。
  - `spell-check`：
    - 文本：输出 `recieve` -> `receive`、`occured` -> `occurred`，包含行/列信息。
    - XML：输出 `Itallian` -> `Italian`（按元素 id 标识）。
  - 退出保存：文本与 XML 文件均成功持久化保存，XML 保存后修改标记清除。
