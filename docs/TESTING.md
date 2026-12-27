# 怎样复查测试结果

[返回报告](../REPORT.md#tests) · [逐条执行结果](verification/tests.csv) · [补测前](verification/before.csv) · [补测后](verification/after.csv)

## 同样的命令，分两次统计

本次在 Windows 上先对 v2.1.0 的源码执行一次，再在只放入构建文件、源码、资源和测试的新目录中复测 v2.1.1。两次执行以下命令，保留各自的 JaCoCo CSV。本地使用 JDK 12.0.1，编译目标为 Java 11。

```powershell
.\mvnw.cmd clean verify checkstyle:check javadoc:javadoc
node --check web/night.js
```

| 统计 | v2.1.0 | v2.1.1 |
|---|---:|---:|
|JUnit 用例|63|87|
|执行过的行 / 全部行|391 / 439|433 / 442|
|命中的分支 / 全部分支|190 / 223|214 / 223|
|Night 未覆盖行数|46|7|
|Story 未覆盖分支数|7|2|
|Checkstyle 违规|0|0|

`verification/tests.csv` 取自新目录的 Surefire XML，按测试类和方法记录。用例名和源文件对应见下方。浏览器流程单独执行，未计入表中的 87 项。JaCoCo 只记录 Maven 测试进程里的 Java 字节码，不能用来衡量浏览器代码。复核逐类 CSV 时，可以分别汇总 LINE_COVERED、LINE_MISSED、BRANCH_COVERED 和 BRANCH_MISSED。覆盖率等于命中数除以命中数与未命中数之和。

## 浏览器回归

先执行 `java -jar target/bell.jar --quiet`，另开一个终端，在同一目录执行以下命令。需要 Chrome、Node.js 和 npm。若已有旧版服务占用端口，应先关闭旧版。

```sh
npm install --prefix e2e --no-save --ignore-scripts playwright-core@1.52.0
node e2e/story.cjs
```

[脚本](../e2e/story.cjs) 先走桌面路线，再切换到 390 × 844 的模拟视口。默认截图为 PNG，保存在 target 下。PowerShell 中设置 `$env:BELL_GALLERY='1'` 后运行可多截取中间场景，得到报告选用的 JPEG。若服务由测试程序用临时端口启动，可用 `BELL_PORT` 指定实际端口。

| 步骤 | 通过条件 |
|---|---|
|标题和经典命令|出现 outside，输入 go south 能看到工具箱|
|音乐和设置|播放进度增加，循环属性已启用，关闭能暂停，刷新后音量仍为 35%|
|错误路线|未录制时进入放映室，主操作提示回同步点|
|回卷与保存|录好三拍后提示回卷，回卷后提示出发，刷新可继续|
|工具路线|修好左镜后能开柜，推理选错有文字反馈，再选正确答案可以继续|
|三个结局|同一检查点依次可到散场、值夜人和末班车|
|窄屏回声路线|不取工具，录下两等两扶，刷新后仍能开柜到检票口|
|异常恢复|隔离窗口写入损坏的 JSON，重新打开标题并进入新游戏，无未捕获异常|

实际运行和自动检查的结果可从 `target/surefire-reports`、`target/site/jacoco`、`target/reports/apidocs` 与 `target/checkstyle-result.xml` 查看。浏览器回归使用 Chrome 验证实际操作结果。

## Java 测试索引

以下方法在本次复测中全部通过。点击类名查看断言，重点场景见[报告第八章](../REPORT.md#tests)。

### [CommandRegistryTest](../test/cn/edu/whut/sept/zuul/CommandRegistryTest.java) · 6 项

- `additionalHandlerCanRun`
- `unknownHasNoHandler`
- `invalidNameDoesNotChangeHelp`
- `duplicateDoesNotReplaceHandler`
- `ignoresCase`
- `helpIncludesNewName`

### [GameIntegrationTest](../test/cn/edu/whut/sept/zuul/GameIntegrationTest.java) · 8 项

- `unknownCommandDoesNotEndGame`
- `invalidMovesLeavePlayerAtEntrance`
- `malformedCommandsDoNotChangeInventoryOrHistory`
- `crossRoomTransferSurvivesBackAndReentry`
- `consoleEntryAcceptsHelpAndQuit`
- `endOfInputStopsCleanly`
- `quitWithArgumentKeepsLoopRunning`
- `fullBagCanUseGroundCookieThenReturnFromTransport`

### [GameSessionTest](../test/cn/edu/whut/sept/zuul/GameSessionTest.java) · 4 项

- `separatePlayersCanPickUpTheSameBook`
- `directActionsMatchTypedCommands`
- `invalidDirectionDoesNotAddHistory`
- `cannotRestartWithAnAlreadyParsedCommand`

### [InventoryTest](../test/cn/edu/whut/sept/zuul/InventoryTest.java) · 11 项

- `cookieFromBagOnlyOnce`
- `duplicateNamesCannotOverwriteEitherItem`
- `overweightLeavesKey`
- `dropsAll`
- `dropAllChecksConflictsBeforeMovingAnything`
- `successfulPickup`
- `cannotDuplicate`
- `emptyBag`
- `missingItem`
- `dropsAtDestination`
- `exactLimit`

### [ItemTest](../test/cn/edu/whut/sept/zuul/ItemTest.java) · 5 项

- `negativeWeight`
- `nullNameIsRejected`
- `normalizesSpaces`
- `showsDescription`
- `blankName`

### [NightHttpTest](../test/cn/edu/whut/sept/zuul/NightHttpTest.java) · 10 项

- `rootServesTheGame`
- `limitCountsUtf8Bytes`
- `musicIsAudioRatherThanAnHtmlError`
- `acceptsExactly32KiB`
- `unknownResourceIsNotServed`
- `differentOriginIsRejected`
- `actionsRequirePost`
- `sameOriginStoryResumesInTheLab`
- `invalidActionDoesNotBreakNextRequest`
- `classicUsesTheSameCommandRules`

### [NightTest](../test/cn/edu/whut/sept/zuul/NightTest.java) · 3 项

- `tabsDoNotShareProgress`
- `classicStopsAtQuit`
- `cannotSkipToEnding`

### [ParserTest](../test/cn/edu/whut/sept/zuul/ParserTest.java) · 5 项

- `unknownVerbPreservesArgument`
- `helpNeedsNoArgument`
- `blankInputIsUnknown`
- `preservesMultiWordArgument`
- `ignoresSurroundingWhitespace`

### [PlayerTest](../test/cn/edu/whut/sept/zuul/PlayerTest.java) · 8 项

- `successfulMove`
- `repeatedVisit`
- `multipleSteps`
- `startsAtEntrance`
- `failedTransportPreservesLocationAndHistory`
- `noHistory`
- `returnsBeforeTransport`
- `failedMoveDoesNotPush`

### [RoomTest](../test/cn/edu/whut/sept/zuul/RoomTest.java) · 6 项

- `findsAndRemovesIgnoringCase`
- `changingOneExitPreservesOthers`
- `descriptionIncludesBothDirectionsInAnyOrder`
- `lookingTwiceKeepsBothItems`
- `exitDoesNotCreateReturnPath`
- `emptyRoomShowsZero`

### [StoryTest](../test/cn/edu/whut/sept/zuul/StoryTest.java) · 17 项

- `emptyRecordingCannotReplacePreviousTape`
- `secondLetterAloneCannotUnlockName`
- `seventhBeatRejectedUntilUndo`
- `repairConsumesToolsAndSurvivesRetry`
- `oneBeatShort`
- `retryClearsAlignmentButKeepsTape`
- `finishedGameOnlyAllowsReturningToGate`
- `firstLetterNeedsTheSafeToo`
- `allEndingsFromOneCheckpoint`
- `sixBeatsAndRetry`
- `waitingBreaksAlignment`
- `firstBeatCanBeSilent`
- `bothMirrorsNeedPower`
- `earlyGateAttemptCanBeRetried`
- `cannotUndoBeforeBeginning`
- `noBoardingWithoutEcho`
- `cannotRepairWithoutTools`

### [TransporterRoomTest](../test/cn/edu/whut/sept/zuul/TransporterRoomTest.java) · 4 项

- `noValidTarget`
- `fixedSeed`
- `ordinaryRoomKeepsVisitor`
- `drawsOnEachVisit`
