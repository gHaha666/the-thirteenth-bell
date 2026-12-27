# 设计图与源码索引

[正式报告](../REPORT.md)内嵌下列全部图。这里列出可单独编辑的 Mermaid 文件，修改时需同步报告中的同名图。系统架构图也出现在首页。

| 问题 | 图源 | 核对对象 |
|---|---|---|
|原始六类怎么分工|[原始 UML](diagrams/original.mmd)|[原版代码](https://github.com/gHaha666/the-thirteenth-bell/tree/9c68839/src/cn/edu/whut/sept/zuul)|
|校门通向哪里|[原始地图](diagrams/map.mmd)|[原版 Game](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/src/cn/edu/whut/sept/zuul/Game.java)|
|输入方向后怎么走|[原始时序](diagrams/flow.mmd)|[原版 Parser](https://github.com/gHaha666/the-thirteenth-bell/blob/9c68839/src/cn/edu/whut/sept/zuul/Parser.java)|
|物品和传送在哪|[扩充地图](diagrams/campus.mmd)|[初始化房间](../src/cn/edu/whut/sept/zuul/GameSession.java)|
|现在由谁分派命令|[重构类图](diagrams/final.mmd)|[Game](../src/cn/edu/whut/sept/zuul/Game.java) 与 [GameSession](../src/cn/edu/whut/sept/zuul/GameSession.java)|
|怎样执行多词命令|[拾取时序](diagrams/dispatch.mmd)|[解析器](../src/cn/edu/whut/sept/zuul/Parser.java) 与 [TakeCommand](../src/cn/edu/whut/sept/zuul/command/TakeCommand.java)|
|回退为什么不会再次触发传送|[移动流程](diagrams/back.mmd)|[Player](../src/cn/edu/whut/sept/zuul/Player.java) 与 [传送室](../src/cn/edu/whut/sept/zuul/TransporterRoom.java)|
|负重由谁计算|[物品关系](diagrams/items.mmd)|[Inventory](../src/cn/edu/whut/sept/zuul/Inventory.java)|
|浏览器怎么使用 Java|[系统结构](diagrams/arch.mmd)|[本机服务](../src/cn/edu/whut/sept/zuul/Night.java) 与 [页面逻辑](../web/night.js)|
|哪些动作会清空录音|[状态转换](diagrams/echo.mmd)|[Story](../src/cn/edu/whut/sept/zuul/Story.java)|
|代码如何进入个人主分支|[版本流程](diagrams/git.mmd)|[已合并 PR](https://github.com/gHaha666/the-thirteenth-bell/pulls?q=is%3Apr+is%3Amerged)|

## 两种输入路径

经典模式的控制台逐行调用同一个会话。浏览器每次重新提交已确认的输入，服务用相同种子重建会话，以保证传送落点和饼干位置不变。故事模式每次也重放输入，但由 Story 判断章节和下一步允许的动作。

`/story` 的文本快照中，第 1～3 行是地点、章节和证据，第 4～6 行是模式、录音和本轮轨道，第 7～9 行是结局、可选动作和提示。空行有意义，不能先过滤空字段。前端按同样的字段顺序读取。地图和状态图只展示正常业务路径，错误请求及长度限制见[测试说明](TESTING.md)。
