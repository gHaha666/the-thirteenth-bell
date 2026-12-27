# 第十三声铃 · The Thirteenth Bell

[**实践报告**](REPORT.md) · [**下载 v2.1.1**](https://github.com/gHaha666/the-thirteenth-bell/releases/download/v2.1.1/bell.jar) · [任务原文](docs/REQUIREMENTS.md) · [开发记录](docs/PLAN.md) · [测试清单](docs/TESTING.md) · [版本变化](CHANGELOG.md)

[![测试与文档](https://github.com/gHaha666/the-thirteenth-bell/actions/workflows/test.yml/badge.svg?branch=master)](https://github.com/gHaha666/the-thirteenth-bell/actions/workflows/test.yml)
[![编码规范](https://github.com/gHaha666/the-thirteenth-bell/actions/workflows/linter.yml/badge.svg?branch=master)](https://github.com/gHaha666/the-thirteenth-bell/actions/workflows/linter.yml)

毕业十年后，有人寄来一张照片。照片上，你旁边的椅子空了。要查清那个人去了哪里，得先想个办法，让自己在两个房间里同时出现。

![第十三声铃，雪夜的校园和停在 23:47 的钟](docs/images/play/bell-title.jpg)

这是软件工程实训任务一的 Java 项目，起点是 [World of Zuul 的六个类](https://github.com/gHaha666/the-thirteenth-bell/tree/9c68839/src/cn/edu/whut/sept/zuul)。**经典模式**保留英文命令，可以检查房间、背包、回退和随机传送。**故事模式**沿用了房间探索的思路，加入三章谜题、六拍回声和三个结局。

| 实验室 · 先留下三拍拉闸动作 | 放映室 · 过去的自己还在供电 |
|---|---|
|![录制三拍](docs/images/play/bell-record.jpg)|![第二拍校准镜片](docs/images/play/bell-echo.jpg)|

## 开始游戏

安装 Java 11 或更高版本，下载上方的 `bell.jar`，在下载目录运行 `java -jar bell.jar`。保留终端窗口。浏览器没有自动打开时，手动访问 [本机地址](http://127.0.0.1:18747/)。按 Ctrl+C 停止服务。运行包包含场景和音乐，无需登录或联网。

- **第一次玩**　选择「新的旅程」，照亮毕业照。进实验室后，按提示录制三次拉闸，回卷，再去隔壁。每次操作推进一拍，读提示不用抢时间。首次点击后音乐开始播放。
- **继续玩**　用同一浏览器选择「继续旅程」。自动存档只保留一个故事进度，开始新旅程会提示覆盖。按 Ctrl+K 搜索动作，Esc 关闭近景。
- **体验原有命令**　选择「经典模式」，依次输入 `go south`、`take tool kit`、`take book`、`take key`、`items`。背包刚好装满，最后一把钥匙会留在地上。用 `back` 返回校门。

| 经典模式 · 输入英文命令 | 故事模式 · 发现第一条线索 |
|---|---|
|![浏览器中的经典命令](docs/images/play/bell-classic.jpg)|![让灯光照到相片上的座位号](docs/images/play/bell-photo.jpg)|

## 从源码运行

使用 JDK 17 可与仓库的自动检查环境保持一致。首次构建会下载依赖。Windows 可双击 `play.cmd`，也可在项目根目录运行下列命令。Linux 和 macOS 用 `./mvnw` 替换 `.\mvnw.cmd`。

```powershell
.\mvnw.cmd clean verify checkstyle:check javadoc:javadoc
java -jar target/bell.jar
```

只运行经典终端时，构建后执行 `java -cp target/classes cn.edu.whut.sept.zuul.Main`。端口 18747 已被旧游戏占用时先关闭旧服务。[v2.1.1 发布包](https://github.com/gHaha666/the-thirteenth-bell/releases/tag/v2.1.1) 已包含存档异常时的启动修复。

## 从哪里读代码

| 想了解的问题 | 源码入口 | 验证 |
|---|---|---|
|新命令如何加入帮助和执行流程|[注册表](src/cn/edu/whut/sept/zuul/command/CommandRegistry.java) · [会话](src/cn/edu/whut/sept/zuul/GameSession.java)|[注册测试](test/cn/edu/whut/sept/zuul/CommandRegistryTest.java)|
|物品超重时会不会丢失|[玩家](src/cn/edu/whut/sept/zuul/Player.java) · [清单](src/cn/edu/whut/sept/zuul/Inventory.java)|[背包测试](test/cn/edu/whut/sept/zuul/InventoryTest.java)|
|连续回退会不会又触发传送|[房间](src/cn/edu/whut/sept/zuul/Room.java) · [传送室](src/cn/edu/whut/sept/zuul/TransporterRoom.java)|[移动测试](test/cn/edu/whut/sept/zuul/PlayerTest.java)|
|过去的自己怎么和现在配合|[故事规则](src/cn/edu/whut/sept/zuul/Story.java) · [界面](web/night.js)|[故事测试](test/cn/edu/whut/sept/zuul/StoryTest.java)|
|为什么刷新还能继续|[本机服务](src/cn/edu/whut/sept/zuul/Night.java) · [页面入口](web/index.html)|[HTTP 测试](test/cn/edu/whut/sept/zuul/NightHttpTest.java) · [浏览器测试](e2e/story.cjs)|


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

```text
src/cn/edu/whut/sept/zuul/   经典模式、故事规则、本机服务和 command 子包
test/                        JUnit 5 单元与集成测试
web/                         HTML、CSS、JavaScript、场景与音频
e2e/                         Chrome 试玩脚本
config/checkstyle/           Java 源码与测试的规范检查规则
.github/workflows/           测试、文档与代码规范检查
docs/                        图、截图、样例运行记录、任务与测试说明
pom.xml                      Maven 依赖、打包与报告生成
```

## 开发与验证

| 阶段 | 主要变化 | Java 测试 |
|---|---|---:|
|[原版行为基线](https://github.com/gHaha666/the-thirteenth-bell/tree/v0.1-baseline)|记录原有三个命令，补标注与回归用例|10|
|[文字版](https://github.com/gHaha666/the-thirteenth-bell/tree/v1.0-final)|九个命令、负重、多级回退和传送|53|
|[雪夜版 v2.1.0](https://github.com/gHaha666/the-thirteenth-bell/releases/tag/v2.1.0)|三章、两条双镜路线、回声提示与配乐|63|
|[v2.1.1](https://github.com/gHaha666/the-thirteenth-bell/releases/tag/v2.1.1)|补充会话、机关和本机服务测试，修复存档异常时的启动问题|87|

最新本地复测的 Java 行覆盖为 **433/442**，分支覆盖为 **214/223**。浏览器测试单独验证两条路线、三个结局、音量设置和存档恢复。点击上方徽章可查看线上主分支检查，具体统计范围见[测试说明](docs/TESTING.md)。

[样例运行记录](docs/baseline.txt) · [设计图索引](docs/DESIGN.md) · [缺陷记录](docs/BUGS.md) · [合并历史](https://github.com/gHaha666/the-thirteenth-bell/pulls?q=is%3Apr+is%3Amerged) · [含剧透的通关路线](docs/V2.md)

## 项目来源

项目由[课程模板](https://github.com/wutaise/world-of-zuul-1-template)复刻，原始游戏作者为 Michael Kölling 和 David J. Barnes。课程资料为《c7-样例工程结构基本说明》。本作场景插画和循环配乐为本项目生成的资源，界面提示音由 Web Audio 合成。玩法与交互参考见[设计阶段记录](docs/Zuul-2.0-迭代设计.md)。
