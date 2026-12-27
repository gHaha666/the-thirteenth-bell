# 《第十三声铃》——基于 World of Zuul 的校园探险游戏设计与实现

**软件工程实训任务一　代码规范与标注**　｜　[项目仓库](https://github.com/gHaha666/the-thirteenth-bell)　·　[课程任务](docs/REQUIREMENTS.md)　·　[项目说明](README.md)

## 摘要

本次实训以 Java 探险游戏 World of Zuul 为基础，围绕命令扩展、游戏状态管理和软件质量验证开展设计与实现。针对样例工程中命令识别与执行逻辑分散的问题，采用命令模式，将命令名称、处理对象及帮助列表统一交由注册表管理。通过独立的玩家对象与游戏会话，实现了房间物品管理、多级回退、随机传送和负重控制等功能。

在此基础上，项目设计了以“回声”为核心的单人协作解谜机制。玩家将一段操作录制下来，回到起点后与先前的动作同步行动，从而完成需要在不同房间同时操作的任务。系统提供经典命令和图形化故事两种交互方式，故事模式包含三个章节、八个地点及三种结局。

项目采用 Javadoc 规范标注源码，通过 Checkstyle 检查编码规范，使用 JUnit 5 和 JaCoCo 验证功能并分析测试覆盖情况。最终本地构建中，87 项 Java 测试全部通过，行覆盖率为 97.96%，分支覆盖率为 95.96%。浏览器自动化测试进一步验证了两条解谜路线、三种结局、存档恢复及音频设置。

**关键词**　World of Zuul　命令模式　状态管理　代码规范　回归测试　版本管理

## 项目成果展示

![雪夜校园主界面，钟楼停在23时47分](docs/images/play/bell-title.jpg)

*图 1　游戏主界面。停在 23 时 47 分的钟楼既是场景的一部分，也是故事第三章密码箱的线索。*

![旧放映室的光束与实验室回声状态](docs/images/play/bell-echo.jpg)

*图 2　双房间协作。玩家在旧放映室校准镜片，右上角显示同一拍内实验室电闸的状态。*

## 目录

| 章节 | 主要内容 |
|---|---|
|[第一章　绪论](#scope)|实训背景、目标与开发环境|
|[第二章　样例工程分析](#original)|六个核心类、UML 类图、地图与命令执行过程|
|[第三章　源代码标注与编码规范](#comments)|分层标注、典型实例与质量检查|
|[第四章　系统总体设计与结构优化](#refactor)|系统架构、命令分派重构与会话管理|
|[第五章　经典模式的功能扩充与实现](#features)|房间物品、多级回退、传送与负重管理|
|[第六章　回声机制与关卡设计](#story)|双时间线、机关判定、线索与结局|
|[第七章　图形化界面与用户交互](#interface)|场景呈现、试玩反馈、音频与存档|
|[第八章　软件测试与质量分析](#tests)|测试设计、覆盖率分析、缺陷修复与回归|
|[第九章　个人软件过程与项目管理](#process)|任务分解、阶段验收、需求调整与缺陷管理|
|[第十章　Git 版本管理与持续集成](#history)|分支与提交规范、版本回溯、发布与自动化检查|
|[第十一章　实践总结与展望](#reflection)|成果总览、个人体会与改进方向|
|[参考文献](#references)|课程资料、样例工程与工具文档|

<a id="scope"></a>

## 第一章　绪论

### 1.1 项目背景

World of Zuul 通过房间和出口表示校园地图。玩家输入一条命令，程序解析命令词及参数，并根据当前位置判断能否移动。样例工程规模较小，一次完整的输入、判断和响应过程可以追溯到具体的方法，适合从源码阅读入手分析类之间的依赖关系。

本次实践以增加房间观察命令 `look` 为切入点。添加这一功能需要解决两个相互关联的问题。一方面，系统需要识别新命令并执行相应操作。另一方面，房间需要保存可供观察的物品，玩家拾取或丢弃物品之后，观察结果还应随之改变。因此，命令处理方式和游戏对象的职责划分成为本项目结构设计的重点。

### 1.2 实训目标与实施范围

本次实训依据课程说明〔1〕，以[样例工程](https://github.com/wutaise/world-of-zuul-1-template)〔2〕为起点，在个人 Fork 中完成源码阅读、标注、重构、功能扩充和测试。为区分结构调整和功能变化带来的影响，先记录样例工程的输入输出，再以相同的输入检查注释整理及命令重构后的行为。对于新增功能，分别设计正常操作、临界条件和失败后的状态检查。

**表 1-1　实训任务与成果对应关系**

| 实训任务 | 实施内容 | 主要成果 |
|---|---|---|
|工程阅读与分析|编译运行样例，追踪一次跨房间移动|[运行记录](docs/baseline.txt)、类图及调用时序图|
|规范标注|整理包、类、方法、参数和关键语句说明|[源码包](src/cn/edu/whut/sept/zuul)、[规范配置](config/checkstyle/checkstyle.xml)|
|结构优化|分离输入输出、命令解析和具体操作|[游戏会话](src/cn/edu/whut/sept/zuul/GameSession.java)、[命令处理包](src/cn/edu/whut/sept/zuul/command)|
|功能扩充|实现玩家、物品、回退、传送及回声解谜|[经典模式](src/cn/edu/whut/sept/zuul/Player.java)、[故事规则](src/cn/edu/whut/sept/zuul/Story.java)与[图形界面](web)|
|软件测试|设计单元测试、集成测试及浏览器回归流程|[Java 测试](test/cn/edu/whut/sept/zuul)、[浏览器脚本](e2e/story.cjs)|
|个人软件过程与项目管理|分解任务，按阶段验收，追踪问题及回归结果|[开发计划](docs/PLAN.md)、[缺陷台账](#process)|
|代码版本管理|按专题建立分支，通过合并请求审查变更并发布版本|[版本记录](CHANGELOG.md)、[持续集成](#history)|

### 1.3 开发环境与技术选型

**表 1-2　开发环境及工具用途**

| 类别 | 技术或工具 | 项目用途 |
|---|---|---|
|开发与运行|Windows、JDK 12.0.1、Chrome|本地开发与桌面端运行，Java 编译目标为 11|
|工程构建|Maven Wrapper、Maven Jar Plugin|管理依赖，打包 Java 类、界面、插画和音频|
|页面交互|HTML、CSS、JavaScript、Canvas|场景布局、交互控件、时间轨道和粒子效果|
|规范与文档|Checkstyle、Javadoc、Markdown、Mermaid|源码检查、接口文档和设计图绘制|
|测试与统计|JUnit 5.11.4、Surefire 3.5.2、JaCoCo 0.8.12、Playwright Core 1.52.0|执行测试、统计覆盖率和验证浏览器操作|
|版本管理|Git、GitHub、GitHub Actions|跟踪变更，以 Ubuntu 和 JDK 17 执行线上检查|

系统保留 Java 控制台入口，同时以 JDK 自带的 HTTP 服务连接浏览器。图形化运行包将页面和资源一并打包，启动后仅监听本机回环地址。采用这一方式可以在同一项目中维护命令交互和场景交互，核心规则仍由 Java 实现。具体构建与启动步骤见[运行说明](README.md)。

<a id="original"></a>

## 第二章　样例工程分析

### 2.1 工程组成与核心类职责

实训采用的样例代码对应提交 [9c68839](https://github.com/gHaha666/the-thirteenth-bell/tree/9c68839/src/cn/edu/whut/sept/zuul)。六个类位于 `cn.edu.whut.sept.zuul` 包中。按一条命令的处理过程，可将其划分为程序入口、游戏控制、输入解析、命令表示、合法性校验和场景管理六项职责。

**表 2-1　样例工程核心类及职责分析**

| 类 | 主要成员及方法 | 职责与协作关系 |
|---|---|---|
|[Main](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/src/cn/edu/whut/sept/zuul/Main.java)|`main`|创建 Game 对象并调用 play，启动游戏|
|[Game](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/src/cn/edu/whut/sept/zuul/Game.java)|`currentRoom`、`createRooms`、`play`、`processCommand`|初始化地图，维护当前位置，组织命令循环并判断是否退出|
|[Parser](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/src/cn/edu/whut/sept/zuul/Parser.java)|`reader`、`getCommand`、`showCommands`|读取一行输入，提取前两个词，调用 CommandWords 校验命令词|
|[Command](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/src/cn/edu/whut/sept/zuul/Command.java)|`getCommandWord`、`getSecondWord`、`isUnknown`|封装解析结果，分别表示命令是否已知、参数是否存在|
|[CommandWords](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/src/cn/edu/whut/sept/zuul/CommandWords.java)|`isCommand`、`showAll`|保存合法命令词，提供查询和帮助列表|
|[Room](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/src/cn/edu/whut/sept/zuul/Room.java)|`setExit`、`getExit`、`getLongDescription`|以方向为键保存相邻房间，生成地点及出口说明|

### 2.2 样例工程 UML 类图

```mermaid
classDiagram
direction LR
class Main {
  +main(String[] args)$
}
class Game {
  -Room currentRoom
  +play()
  -processCommand(Command command) boolean
}
class Parser {
  +getCommand() Command
  +showCommands()
}
class CommandWords {
  +isCommand(String word) boolean
  +showAll()
}
class Command {
  +isUnknown() boolean
  +getSecondWord() String
}
class Room {
  +getExit(String direction) Room
  +getLongDescription() String
}
Main ..> Game : 创建
Game --> Parser : 持有
Game --> Room : 当前房间
Game ..> Command : 执行
Parser --> CommandWords : 校验
Parser ..> Command : 创建
Room "1" --> "0..*" Room : 出口
```

*图 2-1　World of Zuul 样例工程类图*

图 2-1 中，实线箭头表示对象持有的引用，虚线箭头表示创建或调用过程中产生的依赖。Game 持有 Parser 和当前 Room。Parser 使用 CommandWords 判断输入是否合法，并将解析结果封装为 Command 返回给 Game。Command 不持有游戏对象，因此相同的命令可以在不同房间执行，结果取决于当前环境。

Room 的自关联表示每个房间均可通过多个有向出口连接其他房间。两个房间间的往返由两条独立的出口记录表示。Game 保存当前房间的引用即可沿地图移动，无需在处理每个方向时逐一比较房间名称。

### 2.3 校园地图与运行结果

```mermaid
flowchart LR
    P["pub · 酒吧"] -->|east| O["outside · 校门 · 起点"]
    O -->|west| P
    O -->|east| T["theater · 阶梯教室"]
    T -->|west| O
    O -->|south| L["lab · 计算机实验室"]
    L -->|north| O
    L -->|east| A["office · 管理办公室"]
    A -->|west| L
    style O fill:#d1fae5,color:#064e3b,stroke:#047857
```

*图 2-2　样例工程的五个房间与八条有向出口*

校门是游戏起点，向东通往阶梯教室，向西通往酒吧，向南通往实验室。实验室向东连接办公室。`Room.getExit` 按方向查询目标房间，未找到时返回 null。由 Game 决定此时给出移动失败提示，并保留当前位置。

为验证这一行为，我在独立目录编译样例源码，连续输入 `help`、`go`、`go north`、`go south`、`go east`、`back`、`quit now` 和 `quit`。将同一序列的运行结果与保存的[标准输出](docs/baseline.txt)逐行比较，21 行输出一致。

**表 2-2　样例工程运行结果分析**

| 输入 | 运行结果 | 分析 |
|---|---|---|
|`help`|显示 go、quit、help|确定样例支持的三条命令|
|`go`|`Go where?`|已识别移动命令，缺少方向参数|
|`go north`|`There is no door!`|校门没有北出口，位置保持不变|
|`go south`、`go east`|依次到达实验室和办公室|前一次错误移动未影响后续路径|
|`back`|`I don't know what you mean...`|样例的合法词表未包含回退命令|
|`quit now`、`quit`|先提示 `Quit what?`，随后退出|退出操作同时受命令词和参数约束|

![控制台依次输出帮助、无效移动、跨房间移动和退出提示](docs/images/baseline-output.png)

*图 2-3　样例工程的控制台运行记录，输入顺序见表 2-2。*

图 2-3 中有两处输出决定了后续回归测试的设计。向北移动失败后，向南仍能到达实验室，说明错误方向没有改变玩家位置。输入带参数的退出命令后，程序先输出 `Quit what?`，直到下一条无参数的 `quit` 才结束。重构时分别检查当前位置和循环是否继续，就能判断改动有没有影响这两条规则。

### 2.4 命令解析与执行流程

```mermaid
sequenceDiagram
    participant M as Main
    participant G as Game
    participant P as Parser
    participant W as CommandWords
    participant R as 当前 Room
    M->>G: play()
    loop 直到 quit
        G->>P: getCommand()
        P->>W: isCommand("go")
        W-->>P: true
        P-->>G: Command("go","south")
        G->>G: processCommand → goRoom
        G->>R: getExit("south")
        alt 存在出口
            R-->>G: 实验室
            G->>G: 更新 currentRoom 并显示描述
        else 没有出口
            R-->>G: null
            G->>G: 保持当前位置
        end
    end
```

*图 2-4　以 go south 为例的命令处理时序*

执行 `go south` 时，Parser 先识别命令词 go，并将方向 south 保存到 Command 中。Game 调用 `processCommand`，将该命令交给 `goRoom`。只有当前房间存在指定出口时，Game 才更新 currentRoom 并输出目标房间的长描述。

通过对这条调用链的分析，我将输入错误区分为三个层次。未知命令由词表识别，缺少参数由具体命令判断，目标出口是否存在则取决于房间的实际连接关系。这一区分决定了后续重构时各项检查的归属。

### 2.5 结构分析与优化需求

**命令管理。** 在样例工程中，CommandWords 维护合法词表，`Game.processCommand()` 通过条件分支选择具体方法。两处代码虽然没有直接相互调用，却需要保持相同的命令集合。新增命令时，若仅更新词表，帮助列表就可能出现无法执行的命令。因此有必要将命令名称与执行对象建立明确的对应关系。

**输入解析。** Parser 在读取整行输入后只提取前两个词。引入工具箱后，`take tool kit` 中的 kit 将被舍弃。为支持完整物品名，需要保留命令词之后的全部参数，同时将读取输入流与解析字符串分开，使解析过程可以单独测试。

**状态管理。** Game 同时负责初始化、命令循环和位置更新。加入背包及回退功能后，每次移动都需要考虑玩家位置、历史路径和随身物品。将这组状态交给 Player 统一维护，可以将操作结果与所属玩家对应起来，也为不同游戏会话之间的状态隔离提供基础。

<a id="comments"></a>

## 第三章　源代码标注与编码规范

### 3.1 源码标注的层次与原则

标注源码时，我先沿着方法的调用关系确定参数的来源和返回值的用途，再将注释与运行结果逐项对照。样例 Game 的类说明位于包声明之前，文档生成时无法正确归属到 Game 类。整理后将类说明移至类声明处，在 `package-info.java` 中单独定义包的用途。随着命令处理器独立成包，主包和命令包分别记录各自的职责。

**表 3-1　源代码标注内容与实例**

| 层次 | 标注内容 | 代码实例 |
|---|---|---|
|包|模块用途及主要类之间的关系|[游戏主包](src/cn/edu/whut/sept/zuul/package-info.java)、[命令包](src/cn/edu/whut/sept/zuul/command/package-info.java)|
|类与接口|对象职责、实现约定|[Player](src/cn/edu/whut/sept/zuul/Player.java)、[CommandHandler](src/cn/edu/whut/sept/zuul/command/CommandHandler.java)|
|字段|计量单位、取值含义、状态变化|负重以千克计量，历史栈顶保存最近一次成功移动的出发房间|
|构造方法与参数|用 `@param` 和 `@throws` 说明输入条件及异常|[Item](src/cn/edu/whut/sept/zuul/Item.java) 拒绝空名称及负重量|
|方法与返回值|用 `@return` 说明结果及特殊取值|[Room.getExit](src/cn/edu/whut/sept/zuul/Room.java) 在方向没有对应出口时返回 null|
|代码块与关键语句|注明操作顺序及其原因|[Inventory.moveAllTo](src/cn/edu/whut/sept/zuul/Inventory.java) 在转移前检查全部名称冲突|
|测试代码|注明环境条件、测试数据的作用及预期行为|[GameIntegrationTest](test/cn/edu/whut/sept/zuul/GameIntegrationTest.java) 采用固定随机种子复现满载后的扩容过程|

### 3.2 接口契约与方法标注

以命令处理器为例，执行结果中同时包含反馈信息和控制信号。反馈信息写入输出流，布尔返回值用于控制游戏循环。两者的含义在接口处统一说明。

**代码 3-1　命令处理接口的 Javadoc 标注**

```java
/**
 * 执行解析后的输入。
 * @param command 命令及其完整参数
 * @param player 当前玩家
 * @param out 本局的输出流
 * @return 是否结束本局
 */
boolean execute(Command command, Player player, PrintStream out);
```

以拾取物品为例，拿起书后处理器返回 false，表示会话继续运行。拾取超重时处理器同样返回 false，具体原因由输出流传递。若将该返回值解释成操作成功与否，就会混淆命令结果与循环结束条件。各处理器通过 `{@inheritDoc}` 继承接口约定，减少多份说明相互矛盾的可能。

### 3.3 关键语句标注与行为核验

样例的 `quit` 方法只有一个判断分支，注释却多描述了一次交互。我将标注前后的方法开头分别摘录如下。两段代码都来自命令分派重构之前，便于单独比较说明文字的变化。

**代码 3-2　[样例提交 9c68839](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/src/cn/edu/whut/sept/zuul/Game.java) 中的退出方法**

```java
/**
 * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
 * @return 如果游戏需要退出则返回true，否则返回false.
 */
private boolean quit(Command command)
{
    if(command.hasSecondWord()) {
        System.out.println("Quit what?");
```

**代码 3-3　[标注提交 f9ff279](https://github.com/gHaha666/the-thirteenth-bell/commit/f9ff279) 中修订后的退出方法**

```java
/**
 * 检查退出命令。携带参数时提示错误并继续游戏。
 * @param command 待检查的退出命令
 * @return 没有附加参数时返回 true
 */
private boolean quit(Command command) {
    if (command.hasSecondWord()) {
        System.out.println("Quit what?");
```

`Quit what?` 容易被理解为等待确认的提问。顺着 `play` 循环继续追踪，可以看到该方法直接返回 `false`，下一行输入仍由解析器按一条新命令处理。在 `quit now` 之后输入 `help`，程序会显示帮助列表。修订时保留了这一行为，补充参数说明，并把返回 `true` 的条件写明。重构后这条规则由 [QuitCommand](src/cn/edu/whut/sept/zuul/command/QuitCommand.java) 实现，[GameIntegrationTest](test/cn/edu/whut/sept/zuul/GameIntegrationTest.java) 中的 `quitWithArgumentKeepsLoopRunning` 持续验证带参数时循环仍能运行。

对于有先后约束的操作，行内注释主要记录调整顺序可能造成的影响。例如，批量丢弃时若逐件检查并移动，最后一件发生重名冲突，前面的物品可能已经离开背包。因此代码在移动前集中检查两份清单，注释也明确指出提前检查所保护的状态。

### 3.4 编码规范检查与文档生成

[课程模板的工作流](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/.github/workflows/linter.yml) 使用 `github/super-linter@v4`，将 `VALIDATE_ALL_CODEBASE` 设为 `false`，常规检查侧重发生变更的文件。实训需要统一检查 Java 实现与测试源码，还要核对私有成员的文档。将规则写入[项目配置](config/checkstyle/checkstyle.xml)后，本地和 GitHub Actions 都可以通过 Maven 执行同一组检查，定位问题时能直接对照规则名和行号。

**表 3-2　项目采用的 Checkstyle 规则及检查内容〔4〕**

| 类别 | 配置项 | 检查内容 |
|---|---|---|
|命名|`TypeName`、`MethodName`、`MemberName`、`ParameterName`|检查类型、方法、字段和形参的命名形式|
|大括号|`NeedBraces`、`LeftCurly`、`RightCurly`|检查控制语句是否带有大括号及括号位置|
|空白与换行|`FileTabCharacter`、`WhitespaceAfter`、`WhitespaceAround`、`NewlineAtEndOfFile`|检查制表符、分隔符和运算符周围的空白及文件末尾换行|
|导入|`AvoidStarImport`、`UnusedImports`|检查通配符导入和未使用的导入|
|行长|`LineLength`|单行上限为 120 个字符|
|Javadoc|`MissingJavadocType`、`MissingJavadocMethod`|检查适用范围内的类型和方法是否具有文档注释|

[Maven 配置](pom.xml)还将 Javadoc 的可见范围设为 `private`，将 `failOnWarnings` 设为 `true`。这样即使单元测试全部通过，生成文档时出现警告仍会使构建失败。第十章记录了一次由此发现的私有字段漏注问题。增加浏览器界面后，Java 编译无法检查前端脚本，因此在本地和线上都执行 `node --check web/night.js`，再通过浏览器运行具体操作。

本次构建中，Checkstyle 违规数为 0，Javadoc 成功生成，文档入口为 `target/reports/apidocs/index.html`。`quit` 的例子也说明了两类检查各自的作用。工具可以定位缺少的文档，注释里描述的退出条件则由输入序列和测试断言验证。

<a id="refactor"></a>

## 第四章　系统总体设计与结构优化

### 4.1 需求分析与总体架构

项目的功能需求包括直接输入命令探索校园、在房间之间转移物品、按历史路径返回、通过机关完成协作解谜，以及中断后恢复故事进度。结构设计还需满足两项维护要求。增加命令时应尽量缩小修改范围，同一条经典命令从不同入口执行时应产生一致结果。

```mermaid
flowchart TB
    C[终端 Main → Game] --> S[GameSession]
    UI[浏览器 night.js] <-->|动作和偏好| L[(本地存储)]
    UI <-->|本机 HTTP| N[Night]
    N -->|/classic| S
    N -->|/story| R[Story]
    N -->|静态文件| W[页面、插画和音乐]
    S --> P[Parser 与命令表]
    P --> M[玩家、房间与物品]
    R --> T[地点、证据、录音、当前轨道和结局]
```

*图 4-1　系统总体架构及主要数据流*

系统包含交互界面、游戏逻辑和数据保存三部分。控制台入口 Main 通过 Game 读取命令。浏览器通过 Night 提供的本机接口提交操作，其中 `/classic` 使用经典模式会话，`/story` 使用故事模式状态机。用户设置及已确认的故事动作保存在浏览器本地，图片、音乐和页面资源随 JAR 文件分发。

两种模式对移动过程有不同的要求。经典模式按出口自由探索，历史栈支持逐步回退。故事模式的移动还会推进时间，返回同步点时必须区分本轮动作与已取得的证据。将两套规则分别放入 GameSession 和 Story，避免在经典模式的每次行动中附加章节判断。

### 4.2 命令分派方案比较

在样例工程的 `processCommand()` 中，程序依次判断命令是否为 help、go 或 quit。直接增加 look 需要在 CommandWords 中补充合法名称，在 Game 中追加条件分支，并实现房间信息输出。依次增加 take、drop、items 等操作后，这一方法还会继续承担更多命令的分派工作。

**表 4-1　命令处理方案比较**

| 方案 | 新增命令的主要修改位置 | 对维护工作的影响 |
|---|---|---|
|条件分支|合法词表、分派方法、对应动作方法|结构直观，但多处代码需要同步修改|
|枚举与 switch|命令常量及各执行分支|命令名称集中定义，具体操作仍集中在分支中|
|名称与函数映射|登记名称和函数|适合处理短小动作，复杂操作仍需约定参数及上下文|
|命令对象与注册表|独立处理器及注册入口|处理器数量增加，各命令的参数检查与执行过程可分别维护和测试|

结合本项目的实际需求，我选用了命令对象与注册表方案。以 `go` 和 `look` 为例，前者必须有方向参数，后者只允许无参数输入。若在主循环中统一处理参数细节，主循环仍需了解每条命令的使用规则。因此，公共流程只负责查找和调用处理器，参数约束由具体处理器解释。

### 4.3 基于命令模式的统一注册机制

[CommandRegistry](src/cn/edu/whut/sept/zuul/command/CommandRegistry.java) 使用 LinkedHashMap 建立命令词与处理器之间的映射。名称统一转为小写，登记顺序用于生成帮助列表。注册时校验名称，并通过 `putIfAbsent` 防止同名命令覆盖已有实现。

**代码 4-1　命令名称与处理器的注册**

```java
public void register(String word, CommandHandler handler) {
    if (!word.matches("[a-zA-Z]+")
            || handlers.putIfAbsent(word.toLowerCase(Locale.ROOT), Objects.requireNonNull(handler)) != null) {
        throw new IllegalArgumentException("Invalid or duplicate command: " + word);
    }
}
```

同一份注册信息承担三项工作。Parser 通过 `find` 判断输入是否已登记，GameSession 通过 `find` 获取执行对象，HelpCommand 通过 `names` 读取现有名称。命令集合由三个扩充到九个后，帮助列表始终按注册顺序输出。

以新增 `look` 为例，具体行为封装在 [LookCommand](src/cn/edu/whut/sept/zuul/command/LookCommand.java) 中，并在注册表构造方法中增加 `register("look", new LookCommand());`。处理器通过玩家得到当前房间，直接使用其长描述。

**代码 4-2　房间观察命令的实现**

```java
@Override
public boolean execute(Command command, Player player, PrintStream out) {
    out.println(command.hasSecondWord() ? "Usage: look" : player.getRoom().getLongDescription());
    return false;
}
```

对照[房间物品功能的代码差异](https://github.com/gHaha666/the-thirteenth-bell/pull/16/files)，此次扩充涉及房间初始化、物品模型、观察处理器和注册表。当时 Game 中增加的内容用于摆放物品，主循环与解析器均未增加针对 look 的条件分支。这次实际扩充验证了命令分派与业务实现的分离效果。

### 4.4 输入解析与游戏会话管理

为支持多词物品名称，`Parser.parseLine` 对输入进行首尾空白清理、大小写转换和连续空白合并，再使用 `split(" ", 2)` 将文本拆为命令词与完整参数两部分。输入 `take Tool Kit` 时，第二部分为 `tool kit`。同样的规则也适用于方向参数，`go south extra` 会尝试查找完整方向 `south extra`，不会自动忽略多余的词。

```mermaid
sequenceDiagram
    participant U as Game
    participant S as GameSession
    participant P as Parser
    participant R as CommandRegistry
    participant H as TakeCommand
    participant A as Player
    U->>S: step("take Tool Kit")
    S->>P: parseLine
    P->>R: find("take")
    R-->>P: 已登记
    P-->>S: Command("take", "tool kit")
    S->>R: find("take")
    R-->>S: TakeCommand
    S->>H: execute(command,player,out)
    H->>A: take("tool kit")
    A-->>H: 成功或失败提示
    H-->>S: false，继续游戏
    S-->>U: 本次命令的输出
```

*图 4-2　多词物品拾取命令的解析与执行时序*

Game 保留控制台的输入输出和循环控制，GameSession 持有当前玩家、解析器和命令表，并负责地图初始化。会话提供 `step(String)` 与 `step(Command)` 两个入口。文本经解析后进入同一套执行逻辑，处理器生成的反馈由会话收集并返回。游戏退出后，会话拒绝继续更新玩家状态。

将输入与执行分开后，测试可以直接创建会话并连续提交命令。浏览器的经典模式也能使用同一套移动和物品规则。固定随机种子后，一条动作序列可以在两种入口下逐步对照位置与反馈。

### 4.5 重构后的类关系与验证

```mermaid
classDiagram
direction TB
class Game {
  +play()
}
class GameSession {
  +step(String) String
  +step(Command) String
  +finished() boolean
  -createRooms(Random) Room
}
class CommandHandler {
  <<interface>>
  +execute(Command, Player, PrintStream) boolean
}
class CommandRegistry {
  +register(String, CommandHandler)
  +find(String) CommandHandler
  +names() String
}
Main ..> Game : 启动
Game --> GameSession : 会话
GameSession --> Parser
GameSession --> Player
GameSession --> CommandRegistry
GameSession ..> CommandHandler : 调用
Parser --> CommandRegistry : 识别
Parser ..> Command : 创建
CommandRegistry --> "0..*" CommandHandler : 注册
CommandHandler <|.. GoCommand
CommandHandler <|.. HelpCommand
CommandHandler <|.. LookCommand
HelpCommand --> CommandRegistry : 列表
Player --> Room : 位置与历史
Room <|-- TransporterRoom
Room --> Room : 出口
```

*图 4-3　经典模式核心类及其依赖关系*

图 4-3 选取 GoCommand、HelpCommand 和 LookCommand 展示接口实现关系。执行命令时，会话依赖统一的 CommandHandler 接口。新增处理器仍需在注册表登记，但无需为它改动主循环。玩家状态由 Player 维护，Room 负责出口和房间内容，TransporterRoom 通过重写进入方法改变落点。

[CommandRegistryTest](test/cn/edu/whut/sept/zuul/CommandRegistryTest.java) 临时注册 stop 处理器，验证系统能够按名称找到并执行它。另一项测试先保存 go 对应的处理器，再以大小写不同的 Go 重复登记。除了检查抛出异常，还通过 `assertSame` 确认登记失败后原有对象保持不变。两项用例分别验证了扩展能力与已有功能的稳定性。

<a id="features"></a>

## 第五章　经典模式的功能扩充与实现

### 5.1 房间物品管理与环境观察

经典模式保留校园的五个普通房间，在实验室南侧增加传送入口。实验室放置工具箱、书和钥匙，酒吧放置咖啡。每局初始化时，程序从五个普通房间中随机选取一个放置魔法饼干。

```mermaid
flowchart TB
    P["酒吧 pub<br/>coffee · 1 kg"] -->|east| O["校门 outside<br/>起点"]
    O -->|west| P
    O -->|east| T["阶梯教室 theater"]
    T -->|west| O
    O -->|south| L["实验室 lab<br/>tool kit · 3 kg<br/>book · 2 kg · key · 1 kg"]
    L -->|north| O
    L -->|east| A["办公室 office"]
    A -->|west| L
    L -->|south| X{{"传送室"}}
    X -.-> D["随机落点<br/>校门、酒吧、阶梯教室或办公室"]
    style O fill:#d1fae5,color:#064e3b,stroke:#047857
    style X fill:#fef3c7,color:#78350f,stroke:#b45309
```

*图 5-1　经典模式的校园地图与固定物品分布。实线表示方向出口，虚线表示传送关系。*

[Item](src/cn/edu/whut/sept/zuul/Item.java) 将名称、说明和重量封装为物品属性，构造时校验名称及重量。每个房间拥有独立的 [Inventory](src/cn/edu/whut/sept/zuul/Inventory.java)，以规范化名称查找物品，展示时保留物品名称与说明。清单没有固定格数，同一清单内的名称唯一。总重量由现存物品的重量求和得到。

玩家进入房间或执行 `look` 时，Room 将地点描述、出口、物品清单与总重组合成完整反馈。读取描述不改变清单内容。以实验室为例，固定物品总重为 6 kg，若本局饼干也出现在实验室，则总重为 7 kg。

### 5.2 基于栈结构的多级回退

为了实现连续回退，Player 通过 `Deque<Room>` 保存成功移动前的房间。每次移动分为查找出口、确定最终落点和更新玩家状态三个步骤。只有前两步成功才将出发房间压栈。执行 `back` 时直接弹出栈顶，回退操作本身不写入新的历史。

```mermaid
flowchart TD
    A{输入命令} -->|go| B{有出口且能得到落点吗}
    B -->|否| C[提示失败，位置和栈都不变]
    B -->|是| D[把出发房间压栈一次]
    D --> E[到达普通房间或传送落点]
    A -->|back| F{历史栈为空吗}
    F -->|是| C
    F -->|否| H[弹出栈顶并设为当前房间]
```

*图 5-2　普通移动与历史回退的状态更新流程*

**表 5-1　连续移动与回退过程中的历史栈变化**

| 输入 | 当前位置 | 栈内房间，按栈底至栈顶排列 |
|---|---|---|
|初始化|校门|空|
|`go south`|实验室|校门|
|`go east`|办公室|校门、实验室|
|`go north`|办公室，方向无效|校门、实验室|
|`back`|实验室|校门|
|`back`|校门|空|
|`back`|校门，提示无历史记录|空|

表 5-1 中，办公室没有北出口。若程序在判断出口有效性之前压栈，第一次回退就会再次到达办公室。该操作序列能够同时检验错误移动和多级回退，体现了历史记录更新顺序对结果的影响。

### 5.3 随机传送与房间多态

普通 Room 的 `enterFrom` 返回房间本身。[TransporterRoom](src/cn/edu/whut/sept/zuul/TransporterRoom.java) 重写这一方法，从候选集合中过滤出发房间和传送室，再随机选择一个普通房间。若没有合法目标，返回 null，玩家位置和历史均保持不变。

玩家从实验室南侧进入传送室后，移动过程可以分为“经过入口”和“到达落点”两个环节，但只产生一条移动记录。具体实现先调用 `next.enterFrom(room)` 获取最终位置，再执行 `history.push(room)` 和 `room = destination`。因此，落地后回退可以直接返回实验室，避免再次经过传送室引发连续传送。

这一设计保留了统一的方向查询接口。玩家负责处理移动是否成功及如何记录历史，房间负责计算进入后的实际位置。后续若增加具有特殊进入条件的房间，可以沿用同一调用流程。

### 5.4 玩家属性与背包管理

Player 保存姓名、当前位置、访问历史、背包及负重上限。游戏初始化时玩家名为 Explorer，初始最大负重为 5 kg。房间与背包共同使用 Inventory，区别在于玩家拾取物品时还需满足负重要求。

```mermaid
classDiagram
direction LR
Player *-- Inventory : 背包
Room *-- Inventory : 地面
Inventory o-- "0..*" Item : 按名称索引
Player --> Room : 当前位置
class Player {
  -int maxWeight
  +take(String) String
  +drop(String) String
  +eat(String) String
}
class Inventory {
  +find(String) Item
  +weight() long
  ~moveAllTo(Inventory) boolean
}
class Item {
  -String name
  -String description
  -int weight
}
```

*图 5-3　玩家、房间、物品清单与物品的关系*

**表 5-2　玩家物品操作及状态约束**

| 命令 | 功能 | 关键约束 |
|---|---|---|
|`take <物品名>`|将物品从地面移入背包|物品存在、背包无同名项、总重不超过上限|
|`drop <物品名>`|将背包物品放入所在房间|房间接收成功后才从背包删除|
|`drop all`|批量放下背包物品|预先检查全部名称冲突，失败时保留整批物品|
|`items`|显示房间及背包清单|同时输出两处总重与玩家负重上限|
|`eat cookie`|消耗一块饼干，提高负重能力|优先从背包中取用，也允许直接食用地面上的饼干|

拾取过程中需要先验证目标物品、重量与接收结果。以下代码截取自 `Player.take`，此时已确认物品存在。

**代码 5-1　负重判断与物品转移**

```java
if (bag.weight() + item.getWeight() > maxWeight) {
    return "Too heavy! Drop something or eat a cookie.";
}
if (!bag.add(item)) {
    return "Already carrying that item.";
}
room.items().remove(itemName);
return "Taken: " + item.getName();
```

上限判断使用大于号，保证背包恰好达到 5 kg 时仍可拾取。只有背包成功接收物品，方法才删除房间中的对应项。批量丢弃还要处理部分成功的情况。例如，背包中有书和钥匙，目标房间已有一把同名钥匙。程序会在移动书之前检查整批物品，发生冲突时两份清单均保持原状。

### 5.5 魔法饼干与功能联合验证

如果满载时必须先将饼干放进背包，玩家就要先丢弃物品才能扩容。本项目允许直接食用当前房间中的饼干。背包中存在饼干时优先消耗背包内的饼干，消耗成功后上限增加 5 kg。再次输入命令时若两处均无饼干，上限保持不变。

为保证联合测试可重复，采用随机种子 2 固定物品初始位置及传送结果。在该条件下，饼干位于实验室。以下数据取自[输入脚本](docs/day2-input.txt)与[实际输出](docs/day2-output.txt)。

**表 5-3　负重控制、物品转移与路径回退联合测试**

| 操作序列 | 运行结果 | 验证内容 |
|---|---|---|
|进入实验室，执行 `look`|地面共有 4 件物品，总重 7 kg|物品初始化及显示|
|拿起工具箱和书，再尝试拿钥匙|负重 5/5 kg，地面仍有钥匙和饼干|满载边界与失败保护|
|连续两次执行 `eat cookie`|首次扩容至 10 kg，第二次提示无饼干|消耗物品与防止重复生效|
|再次取钥匙，执行 `items`|地面清空，负重为 6/10 kg|扩容后的拾取与清单更新|
|到办公室放下书，再执行 `drop all`|办公室物品共 6 kg，负重为 0/10 kg|跨房间转移与批量操作|
|向北移动失败，回退，再向南传送并回退|两次回退均到达实验室|无效移动与传送对历史栈的影响|

这组测试中，同一把钥匙因超重留在地面，扩容后才被成功拾取。前后结果说明，系统能够在多个命令连续执行时保持物品归属、负重和玩家位置的一致性。

<a id="story"></a>

## 第六章　回声机制与关卡设计

### 6.1 故事背景与场景组织

故事以一张毕业照中空出的座位为线索。毕业十年后，主人公收到一封来信，重返校园寻找十三号乘客林澈的下落。玩家通过灯光观察照片，在放映室取得影像，再结合档案名单和信件还原检票口发生的事件。游戏将调查过程划分为三个章节，八个地点分别承担线索引入、机关操作和结局选择等任务。

**表 6-1　故事章节与机关设计**

| 章节 | 地点 | 任务与核心规则 |
|---|---|---|
|第一章　雪夜归校|积雪校门、物理实验室、旧放映室|录制拉闸动作，保持放映机连续两拍通电，取得影像|
|第二章　被遗忘的名字|校园咖啡馆、雨廊、档案室|协调两面镜子的位置，从档案柜取得乘客名单|
|第三章　第十三声铃|检票口、末班车站|结合线索核对十三号的去向，决定第四拍由谁控制闸机|

设计第一章时，我将经典模式里的一次移动赋予时间成本。实验室电闸必须持续有人维持，操作放映机又必须进入另一间屋子。玩家先在实验室录制一段操作，再返回起点，先前的动作会随当前行动逐拍执行。这段可以反复使用的操作记录称为“回声”。

| 校门来信 | 毕业照中的座位号 |
|:---:|:---:|
| ![校门来信](docs/images/play/bell-letter.jpg) | ![毕业照中的座位号](docs/images/play/bell-photo.jpg) |

*图 6-1　故事第一章的线索引入。信件交代返校原因，玩家通过移动灯光辨认照片上的数字。*

### 6.2 双时间线与状态转换

一拍表示一次离散的游戏行动。移动、等待、维持机关及确认校准等动作推进轨道，查看手帐、阅读提示和拖动滑块不会推进轨道。每轮最多六拍，玩家可以在选择下一步之前检查两条轨道的对应关系。

[Story](src/cn/edu/whut/sept/zuul/Story.java) 用 `tape` 保存最近一次确认的录音，`track` 保存本轮行动，`facts` 保存已经取得的证据和生效的永久改动。轨道中 1 表示维持机关，0 表示等待，M 表示移动，A 表示完成对准，X 表示该拍操作失败。

```mermaid
stateDiagram-v2
    [*] --> Ready: 取下票根
    state "同步点" as Ready
    state "录制" as Rec
    state "行动" as Act
    state "结局" as End
    Ready --> Rec: 开始录制
    Rec --> Rec: 维持、等待或撤回
    Rec --> Ready: 取消并保留旧录音
    Rec --> Ready: 回卷并换成新录音
    Ready --> Act: 移动或等待
    Act --> Act: 推进一拍
    Act --> Ready: 重试保留录音
    Act --> Ready: 过关清空录音并换章
    Act --> End: 第四拍上车或压闸
    Ready --> End: 写回姓名
    End --> Ready: 重选结局
```

*图 6-2　回声录制、同步行动及结局选择的状态转换*

录制和回放共用一条当前轨道。进入录制状态时，系统先清空本轮轨道，保留已经确认的录音。玩家执行回卷后，新的录音才会替换旧录音。由此，撤回一拍、取消录制、回到同步点和进入下一章有了不同的数据处理范围。

**表 6-2　时间控制操作对各项状态的影响**

| 操作 | 本轮轨道 | 已确认的录音 | 已取得的证据 |
|---|---|---|---|
|撤回一拍|删除录制中的最后一拍|保留|保留|
|取消录制|清空|保留|保留|
|回卷|清空|替换为刚录制的动作|保留|
|回到同步点|清空|保留|保留|
|进入下一章|清空|清空|保留并补入新证据|

| 实验室录制拉闸动作 | 回卷后保留录音 |
|:---:|:---:|
| ![实验室录制拉闸动作](docs/images/play/bell-record.jpg) | ![回卷后保留录音](docs/images/play/bell-lab.jpg) |

*图 6-3　回声录制与回卷。录制结束后，三次拉闸动作显示在上排轨道，下排留给本轮行动。*

### 6.3 双房间供电与连续动作判定

第一章采用三拍即可完成的协作任务。移动到放映室占用第一拍，校准镜片和定格影像分别占用第二、三拍。只有后两拍要求实验室电闸持续接通。

**表 6-3　放映室供电任务的双轨执行过程**

| 拍数 | 实验室回声 | 玩家当前行动 | 状态变化 |
|---|---|---|---|
|第 1 拍|维持电闸或等待|进入放映室|改变地点|
|第 2 拍|维持电闸|确认镜片角度为 135°|记录对准状态|
|第 3 拍|维持电闸|定格影像|取得胶卷并进入第二章|

第一关的教学路线采用连续拉闸三拍，便于理解每次点击与轨道位置的关系。按表 6-3 分析，录制“等待、拉闸、拉闸”同样能够通过。测试 `firstBeatCanBeSilent` 专门验证了这条路径，避免把教学示例误写成唯一的通关条件。

另一项约束是校准和确认必须相邻。即使持续供电，若在对准镜片后等待一拍再定格，画面也不能被捕获。`operate` 的关键判断如下。

**代码 6-1　机关供电与相邻拍的联合判断（节选）**

```java
if (!power || (!track.endsWith("A") && aligned)) {
    aligned = false;
    track += "X";
    note = "第 " + beat + " 拍同步中断。请检查回声，连续两拍完成对准和确认。";
} else if (!aligned) {
    aligned = true;
    track += "A";
    note = "已对准。下一拍立刻确认，不要等待。";
}
```

其中，`power` 表示当前拍是否获得远端支持，`aligned` 表示是否已对准。若处于已对准状态，系统还会核对上一拍记录是否为 A。两个条件分别检验“当前是否有电”和“上一步是否刚完成校准”，可区分录音过短与中途等待两种失败原因。

### 6.4 双镜机关与可选解法

第二章延续连续两拍的规则，同时增加工具箱作为替代解法。玩家可以在咖啡馆使用第一章取得的工具箱固定左镜，随后前往档案室校准右镜。此时系统移除随身工具箱，记录左镜已固定的状态，回到同步点后仍保留固定结果。

若未携带工具箱，玩家可录制“等待、等待、扶镜、扶镜”。回卷后，穿过后门和进入档案室各占一拍，随后在第三拍对准右镜，第四拍打开档案柜。两种解法取得同一份名单，进入相同的后续调查流程。

| 校园地图与当前位置 | 档案室右镜校准 |
|:---:|:---:|
| ![校园地图与当前位置](docs/images/play/bell-map.jpg) | ![档案室右镜校准](docs/images/play/bell-mirror.jpg) |

*图 6-4　场景间的移动关系与右镜校准界面*

采用双解法的原因在于，工具箱位于第一章，玩家到达咖啡馆时已无法返回实验室。若工具箱是开柜的必要条件，遗漏物品就会导致后续无法通关。通过回声路线保留另一条可行路径，既能体现物品的用途，也能让玩家继续使用第一章学到的时间配合方法。

### 6.5 线索收集、推理与多结局

故事将照片、胶卷、名单和两封信分别保存在手帐中。照片上的座位号可用于解开抽屉，钟楼时间用于打开检票口的密码箱。胶卷显示乘客下车返回检票口，名单则显示十三号亲自划去了名字。两条线索共同指向他主动留下替其他乘客开闸的事实。

| 随身手帐与证据记录 | 检票口的证据核对 |
|:---:|:---:|
| ![随身手帐与证据记录](docs/images/play/bell-journal.jpg) | ![检票口的证据核对](docs/images/play/bell-deduce.jpg) |

*图 6-5　证据查询与推理选项反馈*

**表 6-4　结局条件与状态判定**

| 结局 | 达成条件 | 对应的游戏结果 |
|---|---|---|
|末班车|玩家在站台于第四拍登车，回声同时压闸|主人公乘车离开|
|值夜人|主人公在检票口于第四拍亲自压闸|林澈离开，主人公留下|
|散场|完成推理并取得两封信，正确写回姓名|两人共同离开|

前三章的行动在结局处形成联系。第一章学会用回声维持机关，第二章决定是否利用工具，第三章则将维持机关的角色交给玩家选择。系统允许从最后一个同步点重新选择，保留已取得的证据，便于比较不同决策产生的结果。

<details>
<summary>图 6-6　末班车与散场结局画面（含剧情结局）</summary>

| 末班车 | 散场 |
|:---:|:---:|
|![末班车结局](docs/images/play/bell-train.jpg)|![散场结局](docs/images/play/bell-end.jpg)|

</details>

<a id="interface"></a>

## 第七章　图形化界面与用户交互

### 7.1 桌面端界面布局

图形界面围绕场景观察与操作决策进行布局。顶部显示校园时间和声音设置，左上区域显示章节、地点与当前任务。场景中的操作标记对应需要调查的对象，底部保留可选动作和最近一次操作的反馈。录制回声后，右下区域同时显示两条轨道，右上小窗显示实验室中的动作。

当玩家需要核对线索时，可以打开手帐和地图。地图用高亮标记当前位置，时间轨道中的每个格子可以单独查看。系统还支持通过 Ctrl+K 搜索当前可用操作，并使用 Esc 退出近景。不同入口最终调用相同的动作处理函数，避免场景标记与底部按钮出现不同的判定结果。

| 经典模式的房间与物品清单 | 故事模式的咖啡馆双镜机关 |
|:---:|:---:|
| ![经典模式的房间与物品清单](docs/images/play/bell-classic.jpg) | ![故事模式的咖啡馆双镜机关](docs/images/play/bell-cafe.jpg) |

*图 7-1　两种交互方式的运行效果。经典模式以文本返回操作结果，故事模式通过场景、交互标记和时间轨道呈现进度。*

### 7.2 场景渲染与动态反馈

[页面样式](web/night.css)通过地点标识切换校园、室内和车站画面。室内场景共用一张分区插画，依据房间设置背景位置。Canvas 图层负责绘制室外雪花与室内尘粒，粒子的位移随帧间隔更新。进入室内时降低粒子数量和运动速度，保留对机关和线索的观察空间。

放映室的亮度与远端供电状态联动。缺少供电时，投影区域保持暗色，主操作提示返回同步点。电闸接通后，放映机出现光束，界面提供校准入口。拖动滑块只改变镜片预览，确认角度后才向游戏逻辑提交动作。

| 未接通电源的放映室 | 通电后的镜片校准 |
|:---:|:---:|
| ![未接通电源的放映室](docs/images/play/bell-dark.jpg) | ![通电后的镜片校准](docs/images/play/bell-lens.jpg) |

*图 7-2　供电状态对场景显示与可用操作的影响*

### 7.3 前后端交互与状态同步

浏览器在本机访问 [Night](src/cn/edu/whut/sept/zuul/Night.java) 提供的资源和操作接口。经典模式将命令逐行送入游戏会话，故事模式则将已确认的动作序列交给 Story 重放。服务端依据当前状态返回允许执行的动作，界面根据结果更新场景和按钮。若出现当前阶段不可用的动作，服务拒绝此次请求。

**表 7-1　故事状态快照的字段组织**

| 字段位置 | 内容 | 界面用途 |
|---|---|---|
|第 1～3 行|地点、章节、证据集合|更新场景、任务、手帐和已取得的物品|
|第 4～6 行|运行模式、录音、本轮轨道|区分录制与回放，确定当前拍对应的远端动作|
|第 7～9 行|结局、可选动作、提示信息|切换结局界面，生成当前操作和反馈|

[界面脚本](web/night.js)在收到有效响应后才确认新的操作记录。请求进行期间限制重复提交，返回标题后丢弃上一局迟到的响应。这样一次有效点击只会对应一次状态变化，读取时间格和浏览线索也不会意外消耗行动。

### 7.4 试玩反馈与新手引导优化

已有试玩反馈集中在两方面。一是进入校园后不清楚调查目标，二是难以理解录制的动作如何影响另一间房间。此外，游戏缺少连续的背景音乐，场景切换时声音较单一。结合第一关的实际操作过程，我将引导调整为与当前行动相关的短提示，并在场景中直接显示远端机关的变化。

**表 7-2　交互问题、改进措施与验证方式**

| 观察或反馈 | 实现措施 | 验证方式 |
|---|---|---|
|返校原因和第一项任务不明确|加入来信、毕业照与座位号显影|新开局后检查来信与照片交互入口|
|录完三拍后不清楚下一步|根据录制长度更新主操作，录满三拍后显示回卷|分别检查录制、回卷、出发三个阶段的操作标记|
|离开实验室后难以判断电闸状态|增加回声小窗和投影亮度变化|比较无录音进入与有效录音进入放映室的结果|
|校准失败后难以定位原因|提示出错拍数，区分重录与返回同步点|检查录音不足、插入等待以及重试后的状态|
|场景缺少持续的听觉氛围|加入循环配乐，音量与机关提示音独立控制|检查播放进度、暂停和刷新后的音量|

新手引导采用状态判断，允许玩家偏离推荐路线。例如，未录音便进入放映室时，系统仍允许进入房间，并通过投影熄灭的场景说明供电条件。返回实验室后，玩家可按提示录制三拍。此过程把“电闸松开导致放映机断电”的因果关系放在实际操作中呈现。

### 7.5 音频管理与设置保存

背景音乐使用随包提供的 `snow.mp3`，在首次主动操作后开始循环播放。页面进入隐藏状态时暂停，重新显示后依据用户设置恢复。按钮、回卷和机关完成等短音效由 Web Audio 合成。背景音乐与提示音分别控制，调低配乐音量时仍可保留操作反馈。

![画面与声音设置界面](docs/images/play/bell-settings.jpg)

*图 7-3　背景音乐音量、机关提示音及场景动态效果设置*

### 7.6 游戏进度持久化

浏览器通过 localStorage 分别保存故事操作记录与界面偏好。玩家选择继续旅程后，服务端将保存的操作按顺序重新执行，恢复地点、线索、已确认录音及本轮行动。保存操作序列的一个优点是无需在 JavaScript 中再实现一套章节推进和证据判定逻辑。

例如，第一章完成回卷但尚未进入放映室时刷新页面。恢复后应处于实验室，上排轨道保留三拍拉闸动作，下排从起点开始。测试进一步检查进入放映室后是否仍能校准镜片，从而验证保留下来的录音确实参与后续计算。

<a id="tests"></a>

## 第八章　软件测试与质量分析

### 8.1 测试目标与方法

本项目将测试分为三个层次。单元测试关注命令解析、物品清单、历史栈及机关判断等局部规则。集成测试通过连续命令或真实 HTTP 请求验证多个对象之间的协作。浏览器自动化测试从页面入口操作游戏，验证界面提示、状态恢复及结局选择是否符合预期。

测试用例围绕操作前的状态、执行条件和执行后的结果进行设计。对于预期失败的操作，在检查提示信息的同时，还需检查后续操作是否能够正常执行。例如，背包超重时提示拒绝拾取，随后扩容并重新拾取同一件物品，可以检验失败路径是否错误地删除了地面物品。

### 8.2 单元测试与边界条件设计

**表 8-1　代表性测试用例与实际结果**

| 编号 | 测试对象 | 输入或前置条件 | 预期结果 | 结果 |
|---|---|---|---|---|
|T01|命令注册|以 Go 重复登记已有的 go|拒绝登记，仍能取得同一个处理器|通过|
|T02|命令解析|输入包含连续空格的多词物品名|完整保留物品参数|通过|
|T03|房间移动|办公室向北移动失败后回退|返回实验室，历史栈没有多余记录|通过|
|T04|随机传送|候选集合中没有可用落点|位置与历史均保持不变|通过|
|T05|负重上限|持有 5 kg 物品，继续拾取 1 kg 钥匙|拒绝拾取，钥匙仍在房间|通过|
|T06|批量丢弃|背包与房间各有一把同名钥匙|整批操作取消，书和钥匙保留在背包|通过|
|T07|录制上限|录满六拍后追加一拍，再撤回并录制等待|拒绝第七拍，修订结果为 111110|通过|
|T08|连续校准|保持供电，在校准和定格之间插入等待|当前章节不推进|通过|
|T09|证据条件|分别只取得第一封信或第二封信|完成推理后仍不能写回姓名|通过|
|T10|服务请求大小|提交 32768 字节和 32769 字节的命令序列|分别返回 200 和 413|通过|

T06 的条件在固定地图中较少出现，因此测试直接准备两把同名钥匙。仅判断返回值会遗漏部分物品已经被转移的情况，测试还检查了地面是否出现书以及背包当前的重量。

**代码 8-1　批量丢弃冲突的回归测试**

```java
@Test
void dropAllChecksConflictsBeforeMovingAnything() {
    player.take("book");
    player.take("key");
    lab.items().add(new Item("key", "Spare", 0));
    assertTrue(player.drop("all").contains("Duplicate"));
    assertNull(lab.items().find("book"));
    assertTrue(player.items().contains("Load: 3/5 kg"));
}
```

在输入长度测试中，使用 `quit` 和换行符作为开头，用空格将输入补至 32768 字节。退出指令会结束命令执行，后面的填充内容不会改变游戏状态。再增加一个空格即可独立判断请求大小限制。此外，另一个用例使用 10923 个汉字“铃”，其 UTF-8 编码长度为 32769 字节，验证程序按实际传输字节数执行限制。

### 8.3 游戏会话与本机服务集成测试

经典模式的一致性测试创建两局使用相同随机种子的游戏。一局输入字符串，另一局直接传入 Command 对象。两局依次执行移动、拾取、传送、回退、查询物品及退出，每一步分别比较输出和当前位置。会话隔离测试则让两位玩家在各自的实验室中取书，检查一局的操作不会移除另一局的物品。

本机服务测试采用独立端口。`Night.start(int port)` 支持测试时传入 0，由操作系统分配空闲端口，正常启动继续使用 18747。测试通过 Java HttpClient 访问该端口，分别检查首页、音乐资源、请求方法、动作序列和响应内容，结束后停止服务。这一改动使测试能够在已有游戏窗口运行的情况下独立执行。

以非法动作测试为例，客户端在取得票根后直接请求登车，服务返回 400。随后的空进度请求仍能正常返回积雪校门，表明前一个请求的异常没有影响下一局初始化。

### 8.4 浏览器自动化测试与缺陷修复

[浏览器测试脚本](e2e/story.cjs)通过 Chrome 操作实际页面，依次验证经典终端、主操作提示、录音保存、两条双镜路线和三个结局。声音测试检查播放进度、循环设置和暂停状态，并将音量调整至 35%，刷新后再次验证音量值。

存档异常测试发现，若本地故事记录包含无法解析的 JSON，页面在显示标题之前就会中断。调试时将隔离测试窗口中的 `bell.story.2` 设为单个左花括号，刷新后“新的旅程”按钮数量为 0，控制台报错 `Cannot access 'timer' before initialization`。

程序已经捕获了 JSON 解析异常，但异常处理调用的 `notify` 需要访问尚未初始化的计时器。为消除这一执行顺序问题，将计时器声明移到首次读取存档之前。修复后执行相同输入，标题正常显示，无效的续玩入口消失，选择新旅程后成功进入积雪校门。该操作已纳入自动化回归流程。

### 8.5 测试结果与覆盖率分析

JUnit 5〔3〕负责执行 Java 测试，JaCoCo〔5〕统计测试过程中执行过的代码行与分支。浏览器回归单独运行，不计入表 8-2 的用例总数。

**表 8-2　Java 测试用例分布**

| 测试范围 | 测试类 | 用例数 |
|---|---|---:|
|解析与命令管理|ParserTest、CommandRegistryTest|11|
|房间及物品属性|RoomTest、ItemTest|11|
|玩家移动与随机传送|PlayerTest、TransporterRoomTest|12|
|背包与物品转移|InventoryTest|11|
|控制台与会话|GameIntegrationTest、GameSessionTest|12|
|剧情与回声机制|StoryTest|17|
|操作重放与 HTTP 服务|NightTest、NightHttpTest|13|
|**总计**|**12 个测试类**|**87**|

首次覆盖率分析显示，48 行未执行代码中有 46 行位于 Night 类。已有用例直接调用 `replay`，能验证游戏重放结果，却跳过了实际请求接收、资源读取和响应发送。单独运行的浏览器测试连接另一个 Java 进程，其执行记录也未计入 Maven 测试进程的 JaCoCo 统计。

根据这一结果，补充了 10 项本机服务测试、11 项故事规则测试和 3 项游戏会话测试。两次测量均使用相同的 Maven 验证命令，分别统计 JaCoCo 的可执行行与分支。测试入口调整后，可执行行总数由 439 行增至 442 行。

**表 8-3　测试用例扩充前后的质量指标**

| 指标 | v2.1.0 | v2.1.1 | 变化 |
|---|---:|---:|---:|
|JUnit 测试用例|63|87|增加 24 项|
|Java 行覆盖率|391/439（89.07%）|433/442（97.96%）|提高 8.89 个百分点|
|Java 分支覆盖率|190/223（85.20%）|214/223（95.96%）|提高 10.76 个百分点|
|测试通过率|100%|100%|全部通过|
|Checkstyle 违规数|0|0|保持为 0|

表中增幅按列出的百分比计算。逐类统计见[扩充前数据](docs/verification/before.csv)与[扩充后数据](docs/verification/after.csv)，测试结果见[用例执行记录](docs/verification/tests.csv)。

补充测试后，Night 的未覆盖行数由 46 行降至 7 行，Story 的未覆盖分支由 7 个降至 2 个。覆盖率的主要增长来自真实请求路径和章节边界条件。两个阶段的测试通过率相同，但后一次测试还能检验旧录音是否被取消操作覆盖、接口能否正确处理超长输入等具体行为。

![JaCoCo 汇总，442 行中有 9 行未执行，223 个分支中有 9 个未执行](docs/images/coverage-2.1.1.png)

*图 8-1　v2.1.1 执行 87 项 Java 测试后的 JaCoCo 汇总*

图 8-1 中第一列百分比表示指令覆盖率。计算表 8-3 的行覆盖率时，取合计行的 `Lines` 总数 442，减去相邻 `Missed` 列中的 9 行，得到 433 行。分支覆盖率同理，223 个分支中命中 214 个。表中两项百分比均按实际计数计算并保留两位小数。

<details>
<summary>图 8-2　经典模式阶段的 JaCoCo 汇总（v1.0-final，53 项测试）</summary>

![经典模式阶段的覆盖率，224 行中有 1 行未执行，88 个分支全部执行](docs/images/final-coverage.png)

这一阶段的统计范围包括经典模式及命令处理包。引入故事规则与本机服务后，可执行代码的范围随之扩大。表 8-3 选取功能范围相近的两个版本比较补充测试的效果。

</details>

### 8.6 独立构建与综合验证

在独立目录中复制源码、资源、测试及构建配置，重新执行 `clean verify checkstyle:check javadoc:javadoc`，并从构建所得 JAR 加载本机服务。Java 测试共执行 87 项，失败、错误和跳过均为 0，代码规范检查和 Javadoc 生成均通过。浏览器回归完成两条双镜路线及三个结局，正常续玩和异常存档启动均符合预期。

项目将各阶段的检查结果按用途保存。Surefire 生成测试明细，JaCoCo 统计 Java 代码覆盖情况，浏览器脚本记录交互过程并保存关键界面。三类结果分别用于核对功能断言、代码执行范围和用户实际看到的结果。

<a id="process"></a>

## 第九章　个人软件过程与项目管理

### 9.1 实训计划与任务分解

实训开始时，我将基础任务拆分为十二项，并在 [GitHub Issues](https://github.com/gHaha666/the-thirteenth-bell/issues?q=is%3Aissue) 中记录任务目标和完成条件。划分任务时先确定各项工作的依赖关系。例如，背包与传送功能都依赖稳定的玩家位置管理，因此先确定移动和回退规则，再进行跨房间物品转移测试。

**表 9-1　基础实训阶段的计划工时与完成情况**

| 工作阶段 | 任务编号 | 计划工时 | 完成情况 |
|---|---|---:|---|
|源码阅读与结构分析|1～2|2 小时|完成工程编译、六类分析、类图和地图|
|源码标注与基线测试|3～5|4.5 小时|完成分层注释、规范检查和 10 项测试|
|命令分派重构|6|2.5 小时|拆分解析与执行，17 项测试通过|
|基础功能扩充|7～9|6 小时|完成房间物品、回退、传送、背包及饼干，45 项测试通过|
|综合回归与文档整理|10～12|7 小时|完成 53 项测试、工作流检查与基础实训报告|
|**合计**|**12 项任务**|**22 小时**|**完成基础实训阶段目标**|

第一轮按阶段里程碑验收，未逐任务单独计时。表 9-1 中的 22 小时为计划工时，完成情况依据任务记录、测试结果和合并记录确定。第二轮任务见[开发计划](docs/PLAN.md)，包括游戏会话拆分、回声规则实现、图形界面开发及运行包发布。

### 9.2 需求调整与进度管理

初步设计将双镜谜题安排为独立的开发阶段。在实现实验室供电任务时，我发现两种机关对时序的要求相同，都需要先完成对准，再在下一拍确认。差异主要集中在第二章允许用工具箱持续维持机关。因此，两个关卡共用 `operate` 处理连续操作，供电条件则由 `powered` 统一判断。测试时保留工具箱和录音两条独立路线。

试玩反馈促使开发重点转向第一章的操作引导。通过[任务 30](https://github.com/gHaha666/the-thirteenth-bell/issues/30)记录初次游玩时出现的理解困难和声音需求，再将完成条件细化为开场可定位目标、回卷后能找到出发入口、远端动作可见以及音乐可独立调整。相应的实现和检查记录集中在 [PR 31](https://github.com/gHaha666/the-thirteenth-bell/pull/31)。

### 9.3 全周期缺陷管理与回归验证

整理开发记录时，我按问题最早出现的阶段编号，并将每次修复需要检查的结果写在同一行。对于构建问题，要确认原来中断的步骤能够执行完毕。对于游戏操作，还要检查修复后能否继续完成下一步任务。

**表 9-2　全周期缺陷管理台账**

| 编号 | 发现阶段 | 现象 | 根因与修复 | 回归验证 |
|---|---|---|---|---|
|D01|样例标注|`quit now` 后没有出现注释所说的确认交互|方法只返回继续循环的标志。[修订方法说明](https://github.com/gHaha666/the-thirteenth-bell/commit/f9ff279)，补齐参数与返回条件|紧接着输入 `help`，帮助列表正常显示，见 3.3 节|
|D02|基线构建|[线上任务](https://github.com/gHaha666/the-thirteenth-bell/actions/runs/51542188538)在执行测试前中止|Wrapper 下载 Maven 失败，线上改用运行环境已安装的 Maven|[PR 14 的检查](https://github.com/gHaha666/the-thirteenth-bell/pull/14/checks)完成构建与测试|
|D03|命令重构|17 项测试通过，JDK 17 生成文档失败|私有字段缺少说明，[补充字段注释](https://github.com/gHaha666/the-thirteenth-bell/commit/1298423)，保留原有警告处理规则|[PR 15 的检查](https://github.com/gHaha666/the-thirteenth-bell/pull/15/checks)通过文档生成步骤|
|D04|第一章试玩|完成三拍录制后容易误点重录|主操作未随进度更新，[按拍数和回卷状态切换提示](https://github.com/gHaha666/the-thirteenth-bell/commit/ecb655d)|录满三拍提示回卷，回卷后引导前往放映室，见表 7-2|
|D05|场景联调|进入放映室时背景短暂露白|居中定位与鼠标视差共用过渡效果，[分离固定定位与动态位移](https://github.com/gHaha666/the-thirteenth-bell/commit/57124cc)|[检查画面边界](https://github.com/gHaha666/the-thirteenth-bell/commit/1cb1865)，确认切换后背景覆盖整个窗口|
|D06|存档回归|存档损坏时标题无法加载|错误提示提前访问未初始化的 `timer`，将其声明移到首次读取存档之前|[浏览器回归](e2e/story.cjs)写入不完整的 JSON 后刷新，确认可开始新旅程并进入校门|

D06 的验收条件来自实际操作。即使页面已经恢复显示，若仍提供失效的“继续旅程”入口，玩家仍会遇到同一问题。因此，回归脚本同时检查标题、续玩入口和新游戏的起始地点。各项复现步骤见[缺陷记录](docs/BUGS.md)。

<a id="history"></a>

## 第十章　Git 版本管理与持续集成

### 10.1 个人仓库与专题分支管理

本项目由课程模板仓库 Fork 至个人账号后克隆到本地。远程名称 `origin` 对应个人仓库，`upstream` 指向课程模板并禁用推送。开发分支的提交、合并及版本标记均在个人仓库完成。

```mermaid
flowchart LR
    A[Issue 写清问题] --> B[分支开发及本地验证]
    B --> C[提交并推送个人 Fork]
    C --> D[PR 到个人 master]
    D --> E{两项检查}
    E -->|失败| B
    E -->|通过| F[合并后复测]
    F --> G[阶段标签或发布包]
```

*图 10-1　个人仓库的任务、分支、检查及合并流程*

主分支 `master` 保留已合并的阶段成果。专题分支按“工作类型/任务名称”命名，任务名采用小写英文，多个单词以短横线连接。分支名称说明变更目的，合并请求（Pull Request，简称 PR）保留文件差异和检查记录。表 10-1 按工作类型列出各阶段使用的分支，链接指向对应的合并请求。

**表 10-1　专题分支命名与任务清单**

| 命名规则 | 主要用途 | 分支及合并记录 |
|---|---|---|
|`docs/*`|源码分析、报告和仓库说明|[docs/project-analysis](https://github.com/gHaha666/the-thirteenth-bell/pull/13)、[docs/final-report](https://github.com/gHaha666/the-thirteenth-bell/pull/20)、[docs/rename-repository](https://github.com/gHaha666/the-thirteenth-bell/pull/21)|
|`build/*`|构建配置、规范检查及测试环境|[build/baseline-quality](https://github.com/gHaha666/the-thirteenth-bell/pull/14)|
|`refactor/*`|调整命令分派和会话职责|[refactor/command-system](https://github.com/gHaha666/the-thirteenth-bell/pull/15)、[refactor/session](https://github.com/gHaha666/the-thirteenth-bell/pull/26)|
|`feat/*`|经典模式的物品、移动与负重|[feat/room-items](https://github.com/gHaha666/the-thirteenth-bell/pull/16)、[feat/player-back-transporter](https://github.com/gHaha666/the-thirteenth-bell/pull/17)、[feat/inventory-cookie](https://github.com/gHaha666/the-thirteenth-bell/pull/18)|
|`feat/*`|故事规则、界面与引导|[feat/echo-demo](https://github.com/gHaha666/the-thirteenth-bell/pull/27)、[feat/night-ui](https://github.com/gHaha666/the-thirteenth-bell/pull/28)、[feat/first-night](https://github.com/gHaha666/the-thirteenth-bell/pull/31)|
|`test/*`|回归测试、缺陷修复和发布验收|[test/full-suite](https://github.com/gHaha666/the-thirteenth-bell/pull/19)、[test/release](https://github.com/gHaha666/the-thirteenth-bell/pull/29)、[test/release-2.1.1](https://github.com/gHaha666/the-thirteenth-bell/pulls?q=is%3Apr+head%3Atest%2Frelease-2.1.1)|

以命令重构为例，[任务 6](https://github.com/gHaha666/the-thirteenth-bell/issues/6)确定了统一命令注册和分离输入输出的目标，`refactor/command-system` 分支记录实现及测试，[PR 15](https://github.com/gHaha666/the-thirteenth-bell/pull/15)集中展示文件差异和检查过程。合并后使用 `v0.2-refactor` 标记该状态，后续新增物品功能时可以据此比较命令处理部分的变化。

### 10.2 提交规范与历史版本回溯

提交以一项可以说明和验证的改动为单位。标题用动词说明改动对象及结果，涉及缺陷时写清触发条件，合并记录保留 PR 编号。例如，[70b1669](https://github.com/gHaha666/the-thirteenth-bell/commit/70b1669) 的标题是“把命令分派移到注册表，解析输入时保留完整参数”。核对这次改动时，可以分别检查注册表中的处理器和多词物品名的解析结果。随后发现的 JDK 17 文档问题单独记录在 [1298423](https://github.com/gHaha666/the-thirteenth-bell/commit/1298423)，便于区分行为变更与说明文字修订。

回溯时先确定需要比较的阶段。若只需阅读样例，直接导出指定提交的源码即可。若要运行历史测试，则可在独立工作目录检出标签，保持当前开发目录不变。

**代码 10-1　查看主干、导出样例及复查历史版本**

```powershell
# 在仓库根目录查看主干合并顺序
git log --first-parent --oneline --decorate

# 导出最初的六个 Java 类
git archive --format=zip -o ../zuul-9c68839.zip 9c68839 src

# 在相邻目录复查标注阶段的行为基线
git worktree add --detach ../zuul-baseline v0.1-baseline
Push-Location ../zuul-baseline
.\mvnw.cmd test
Pop-Location

# 比较存档恢复逻辑与对应的浏览器用例
git diff v2.1.0 v2.1.1 -- web/night.js e2e/story.cjs
```

`9c68839` 保留课程样例的输入输出逻辑，`v0.1-baseline` 则包含构建配置和 10 项基线测试。使用最后一条命令可以同时看到 `timer` 声明位置的调整和损坏存档的复现步骤，对应表 9-2 的 D06。

### 10.3 版本演进与发布

**表 10-2　个人仓库的主要开发阶段与版本记录**

| 合并日期 | 版本标签 | 完成内容 | 合并记录 |
|---|---|---|---|
|12 月 24 日|[v0.1-baseline](https://github.com/gHaha666/the-thirteenth-bell/tree/v0.1-baseline)|样例分析、规范标注与 10 项基线测试|[13](https://github.com/gHaha666/the-thirteenth-bell/pull/13)、[14](https://github.com/gHaha666/the-thirteenth-bell/pull/14)|
|12 月 25 日|[v0.2-refactor](https://github.com/gHaha666/the-thirteenth-bell/tree/v0.2-refactor)|命令注册及处理器分离，17 项测试通过|[15](https://github.com/gHaha666/the-thirteenth-bell/pull/15)|
|12 月 25 日|[v1.0-final](https://github.com/gHaha666/the-thirteenth-bell/tree/v1.0-final)|经典模式功能扩充，53 项测试通过|[16](https://github.com/gHaha666/the-thirteenth-bell/pull/16)、[17](https://github.com/gHaha666/the-thirteenth-bell/pull/17)、[18](https://github.com/gHaha666/the-thirteenth-bell/pull/18)、[19](https://github.com/gHaha666/the-thirteenth-bell/pull/19)、[20](https://github.com/gHaha666/the-thirteenth-bell/pull/20)|
|12 月 26 日|[v1.1-session](https://github.com/gHaha666/the-thirteenth-bell/tree/v1.1-session)|独立游戏会话与输入接口|[26](https://github.com/gHaha666/the-thirteenth-bell/pull/26)|
|12 月 26 日|[v1.2-echo](https://github.com/gHaha666/the-thirteenth-bell/tree/v1.2-echo)|回声、双镜与结局判断|[27](https://github.com/gHaha666/the-thirteenth-bell/pull/27)|
|12 月 26 日|[v1.3-night](https://github.com/gHaha666/the-thirteenth-bell/tree/v1.3-night)|本机服务、图形界面与资源打包|[28](https://github.com/gHaha666/the-thirteenth-bell/pull/28)|
|12 月 26 日|[v2.0.0](https://github.com/gHaha666/the-thirteenth-bell/releases/tag/v2.0.0)|三章联动、界面自动化测试与运行包发布|[29](https://github.com/gHaha666/the-thirteenth-bell/pull/29)|
|12 月 27 日|[v2.1.0](https://github.com/gHaha666/the-thirteenth-bell/releases/tag/v2.1.0)|开场引导、回声小窗与背景音乐，63 项测试通过|[31](https://github.com/gHaha666/the-thirteenth-bell/pull/31)|
|12 月 27 日|[v2.1.1](https://github.com/gHaha666/the-thirteenth-bell/releases/tag/v2.1.1)|修复损坏存档启动异常，87 项测试通过，完成实训报告|[合并记录](https://github.com/gHaha666/the-thirteenth-bell/pulls?q=is%3Apr+head%3Atest%2Frelease-2.1.1)|

表 10-2 的最后两个版本对应表 8-3 的两次测量。[版本差异](https://github.com/gHaha666/the-thirteenth-bell/compare/v2.1.0...v2.1.1)中，补充的 24 项 Java 测试分布在本机服务、故事规则和会话管理三个部分。浏览器脚本另行验证存档异常后的启动过程。版本标签用于查阅当时的源代码，发布页中的 `bell.jar` 包含运行所需的界面和音频资源。

### 10.4 持续集成与构建结果核验

项目通过两项 GitHub Actions 工作流检查变更。[Checkstyle 工作流](.github/workflows/linter.yml)检查 Java 实现与测试的编码规范。[测试与文档工作流](.github/workflows/test.yml)执行 Maven 验证、文档生成、前端脚本语法检查和浏览器回归，并保留测试报告、运行包和截图。检查记录可与每次合并的代码差异对应。

在命令重构阶段，17 项 Java 测试已通过，但线上构建在 Javadoc 阶段失败。根据[构建日志](https://github.com/gHaha666/the-thirteenth-bell/actions/runs/51784948572)，JDK 17 在生成文档时报告部分私有字段缺少说明。对相关字段[补充注释](https://github.com/gHaha666/the-thirteenth-bell/commit/1298423)后，沿用相同检查条件重新验证，构建通过。

![主干提交 80dd2cb 的规范检查和测试文档检查均成功](docs/images/ci-results.png)

*图 10-2　经典模式综合回归阶段的 GitHub Actions 运行记录（提交 80dd2cb）*

图中两次运行的 `head_sha` 相同，表明[规范检查](https://github.com/gHaha666/the-thirteenth-bell/actions/runs/51786899571)和[测试与文档检查](https://github.com/gHaha666/the-thirteenth-bell/actions/runs/51786899614)针对同一份代码。核对后续版本时，同样从合并记录进入对应的检查页面，按提交编号匹配运行结果。测试工作流将 Surefire 明细、JaCoCo 报告、Javadoc、运行包和浏览器截图保存在 `verification` 构建产物中。各阶段的[设计图](docs/DESIGN.md)、[测试记录](docs/TESTING.md)和[版本说明](CHANGELOG.md)也可按版本标签查阅。

<a id="reflection"></a>

## 第十一章　实践总结与展望

### 11.1 实践成果总览

本次实训完成了 World of Zuul 样例工程的运行分析、UML 建模、Javadoc 标注和命令处理重构。经典模式支持九条命令，玩家可以查看房间物品、管理负重、连续回退，并在随机传送后返回出发地点。图形化故事模式进一步引入回声录制与回放，将一次移动的时间成本应用到供电、双镜和检票三个任务中。

从实现到验证，项目保留了可对应到源码的用例、运行结果和版本记录。最终本地验证通过 87 项 Java 测试，行覆盖率达到 97.96%，分支覆盖率达到 95.96%。两条双镜路线与三种结局均通过浏览器自动化回归，存档异常时也能重新进入游戏。

### 11.2 个人能力成长与工程体会

**规范意识**

这次整理注释，给我印象最深的是退出命令。根据“再次确认退出”的说明，读取用户回答应该是退出流程的一部分。可把 `quit now` 和 `help` 连在一起执行后，屏幕上直接出现了帮助列表。再看源码，退出方法里根本没有第二次读取输入的操作。这个细节改变了我写方法说明的习惯。现在遇到一个返回布尔值的方法，我会先去看调用它的代码，确认返回值到底决定了什么。像命令处理器的 `execute`，把“是否结束本局”这几个字写准确，就能解释为什么成功拾取物品后仍然返回 false。

**面向对象重构**

以前读类图时，我习惯沿着箭头寻找调用关系。这次增加传送室时，我碰到的具体问题是，进入传送室之后执行回退，究竟应该回到入口还是实验室。把一次移动写成操作序列后，才看清玩家只发出了一次移动命令，所以历史里也只应增加一个出发地点。最终由房间计算落点，由玩家在移动成功后记录历史。这个例子让我对类的职责有了更具体的理解。决定一段逻辑放在哪里，可以先找出它要维护的那份数据，再看哪些操作有权改变它。

**测试与版本纪律**

整理覆盖率时，最初让我困惑的是，浏览器已经可以完整通关，Night 类却还有 46 行没有执行记录。追到进程和请求入口后，才发现自己一直在用两种不同范围的结果判断同一件事。把服务启动方法单独提取出来以后，JUnit 可以直接通过端口发出请求，接口测试也能和正在运行的游戏分开。

这次排查也让我重新看待提交记录。复查放映室背景问题时，定位样式的改动和检查画面边界的测试分在两次提交中，要对照两处才能看清修复依据。以后处理类似的小缺陷，我会尽量把能复现问题的用例和对应修复放进同一次提交，在说明里写清触发条件。这样过一段时间再回看，仍能判断当时为什么要改这一行。

### 11.3 项目现存局限与后续改进方向

当前故事进度以完整动作序列保存。随着章节增加，每次重放需要处理的记录也会增长。下一步计划在章节切换时保存包含版本号的状态快照，仅重放最近一次快照之后的动作。改动前将保留现有的完整重放方式作为对照，比较同一串操作在两种方式下得到的地点、证据、录音和结局，确认已有进度可以继续使用。

经典模式的物品清单以名称作为唯一标识，适合当前固定地图。若扩展到不同房间存在同名钥匙的情形，仅凭名称无法判断玩家要使用哪一把。后续可为物品增加独立编号，保留名称作为显示和查询条件，出现多个匹配项时再提供选择。已有的同名冲突和批量丢弃测试可以作为调整数据结构时的回归依据。

<a id="references"></a>

## 参考文献

[1] c7-样例工程结构基本说明[Z]. 软件工程实训课程资料, PDF.

[2] KÖLLING M, BARNES D J. [World of Zuul 课程样例工程](https://github.com/wutaise/world-of-zuul-1-template/tree/9c68839)[CP/OL]. GitHub, 版本 9c68839 [2026-12-27].

[3] BECHTOLD S, BRANNEN S, LINK J, et al. [JUnit 5 User Guide](https://docs.junit.org/5.11.4/user-guide/index.html)[EB/OL]. Version 5.11.4 [2026-12-27].

[4] Checkstyle. [Standard Checks](https://checkstyle.org/checks.html)[EB/OL]. [2026-12-27].

[5] JaCoCo. [Coverage Counters](https://www.jacoco.org/jacoco/trunk/doc/counters.html)[EB/OL]. [2026-12-27].
