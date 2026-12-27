# 问题如何复现，修复以后怎样检查

[首页](../README.md) · [实践报告](../REPORT.md) · [用例清单](TESTING.md)

| 现象 | 复现或定位方法 | 原因和处理 | 验证依据 |
|---|---|---|---|
|quit 的说明与行为不同|依次输入 `quit now`、`help`|没有确认对话，带参数会继续游戏。修正注释，保留行为|[标注修改](https://github.com/gHaha666/the-thirteenth-bell/commit/f9ff279) · `quitWithArgumentKeepsLoopRunning`|
|工作流没开始测试就退出|检查 Maven 下载阶段|Wrapper 下载失败，线上改用运行器里的 Maven|[第一次失败](https://github.com/gHaha666/the-thirteenth-bell/actions/runs/51542188538) · [同一阶段复测](https://github.com/gHaha666/the-thirteenth-bell/pull/14/checks)|
|17 项测试通过，文档检查失败|对照 JDK 12 和 17 的输出|私有字段缺少文档，补齐说明|[失败记录](https://github.com/gHaha666/the-thirteenth-bell/actions/runs/51784948572) · [改动](https://github.com/gHaha666/the-thirteenth-bell/commit/1298423)|
|脚本错误没有在 Java 构建时发现|单独执行 `node --check web/night.js`|将语法检查及浏览器试玩加入测试工作流|[工作流](../.github/workflows/test.yml)|
|录完之后容易再次点录制|拉闸三次，观察中心按钮|主操作随录制、回卷和供电变化|[引导修改](https://github.com/gHaha666/the-thirteenth-bell/commit/ecb655d) · [录完三拍](images/play/bell-record.jpg)|
|进入放映室时背景露出空白|切房间时查看背景边界|分离画面居中定位和鼠标视差过渡|[修复](https://github.com/gHaha666/the-thirteenth-bell/commit/57124cc) · [断言](https://github.com/gHaha666/the-thirteenth-bell/commit/1cb1865)|
|损坏的故事存档导致标题无法加载|在隔离的浏览器测试中让 `bell.story.2` 含不完整 JSON，再刷新|错误提示提前访问了 timer。将声明移到首次读取之前|[回归脚本](../e2e/story.cjs) 末段，已在 v2.1.1 中通过|

## 存档异常的判断依据

旧版初次加载报 `Cannot access 'timer' before initialization`，找不到“新的旅程”。修复后必须同时满足以下条件。

1. 标题重新出现，页面没有未捕获异常。
2. 界面不显示无法使用的“继续旅程”。
3. 点击“新的旅程”后能进入积雪校门。

测试窗口由脚本创建，和日常使用的浏览器进度分开。已验证损坏 JSON 的回退行为，尚未覆盖所有能解析但内容无效的历史。
