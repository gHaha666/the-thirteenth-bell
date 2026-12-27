# 第十三声铃 · 版本记录

[项目首页](README.md) · [完整报告](REPORT.md) · [标签列表](https://github.com/gHaha666/the-thirteenth-bell/tags)

## v2.1.1 · 存档恢复与回归测试

- 游戏遇到无法解析的存档时，可以显示提示并回到标题。已有损坏进度无法自动修复。
- 提取本机服务启动方法。运行端口仍为 18747，测试能申请空闲端口。Maven 工程版本更新为 2.1.1。
- 增加 24 项 Java 测试和浏览器异常恢复步骤，补充注释、统计原表及操作截图。[复测说明](docs/TESTING.md)

## 已有标签

| 日期 | 标签 | 变化 | 主要记录 |
|---|---|---|---|
|12 月 27 日|[v2.1.0](https://github.com/gHaha666/the-thirteenth-bell/releases/tag/v2.1.0)|雪夜来信、分步指引、回声小窗、配乐与音量设置|[PR 31](https://github.com/gHaha666/the-thirteenth-bell/pull/31)|
|12 月 27 日|[v2.1.1](https://github.com/gHaha666/the-thirteenth-bell/releases/tag/v2.1.1)|损坏存档启动修复、87 项测试及十一章实训报告|[合并记录](https://github.com/gHaha666/the-thirteenth-bell/pulls?q=is%3Apr+head%3Atest%2Frelease-2.1.1)|
|12 月 26 日|[v2.0.0](https://github.com/gHaha666/the-thirteenth-bell/releases/tag/v2.0.0)|三章可完整试玩，检查存档恢复和三种结局|[PR 29](https://github.com/gHaha666/the-thirteenth-bell/pull/29)|
|12 月 26 日|[v1.3-night](https://github.com/gHaha666/the-thirteenth-bell/tree/v1.3-night)|本地服务、浏览器页面和单个 JAR 入口|[PR 28](https://github.com/gHaha666/the-thirteenth-bell/pull/28)|
|12 月 26 日|[v1.2-echo](https://github.com/gHaha666/the-thirteenth-bell/tree/v1.2-echo)|回声、双镜、末班车和结局条件|[PR 27](https://github.com/gHaha666/the-thirteenth-bell/pull/27)|
|12 月 26 日|[v1.1-session](https://github.com/gHaha666/the-thirteenth-bell/tree/v1.1-session)|提取可以独立运行的经典会话|[PR 26](https://github.com/gHaha666/the-thirteenth-bell/pull/26)|
|12 月 25 日|[v1.0-final](https://github.com/gHaha666/the-thirteenth-bell/tree/v1.0-final)|完成物品、负重、回退及传送的第一轮交付|[PR 20](https://github.com/gHaha666/the-thirteenth-bell/pull/20)|
|12 月 25 日|[v0.2-refactor](https://github.com/gHaha666/the-thirteenth-bell/tree/v0.2-refactor)|把输入解析和命令执行拆开|[PR 15](https://github.com/gHaha666/the-thirteenth-bell/pull/15)|
|12 月 24 日|[v0.1-baseline](https://github.com/gHaha666/the-thirteenth-bell/tree/v0.1-baseline)|整理注释，固定原版命令行为|[PR 14](https://github.com/gHaha666/the-thirteenth-bell/pull/14)|

日期按本地合并记录整理。最早的样例代码为 [9c68839](https://github.com/gHaha666/the-thirteenth-bell/tree/9c68839)，基线标签已含标注和测试。

## 可以对照的修改

[标注前后](https://github.com/gHaha666/the-thirteenth-bell/compare/9c68839...v0.1-baseline) · [命令重构](https://github.com/gHaha666/the-thirteenth-bell/compare/v0.1-baseline...v0.2-refactor) · [功能扩充](https://github.com/gHaha666/the-thirteenth-bell/compare/v0.2-refactor...v1.0-final) · [交互调整](https://github.com/gHaha666/the-thirteenth-bell/compare/v2.0.0...v2.1.0) · [存档修复与补测](https://github.com/gHaha666/the-thirteenth-bell/compare/v2.1.0...v2.1.1)
