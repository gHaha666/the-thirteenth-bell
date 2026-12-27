const { chromium } = require("playwright-core");
const assert = require("node:assert/strict");
(async () => {
  const browser = await chromium.launch({ channel: "chrome", headless: true });
  try {
    const page = await browser.newPage({
      viewport: { width: 1366, height: 768 },
    });
    page.setDefaultTimeout(20000);
    const errors = [];
    page.on("pageerror", (e) => errors.push(e.message));
    // 只在整理报告时多截取中间步骤，普通 CI 保留原有的 PNG 产物。
    const capture = process.env.BELL_GALLERY === "1";
    const snap = async (name, extra = false) => {
      if (!capture && extra) return;
      if (capture) {
        await page.waitForTimeout(800);
        await page.screenshot({
          timeout: 60000,
          path: "target/" + name + ".jpg",
          quality: 90,
        });
      } else {
        await page.screenshot({
          timeout: 60000,
          path: "target/" + name + ".png",
        });
      }
    };
    const ui = (x) => page.locator('[data-ui="' + x + '"]').click();
    const act = async (a) => {
      await page.waitForFunction(() => !busy);
      await page
        .locator('[data-act="' + a + '"]')
        .first()
        .click();
      await page.waitForFunction(() => !busy);
    };
    const seq = async (s) => {
      for (const a of s.split(" ")) await act(a);
    };
    const dial = async (a, x) => {
      await act(a);
      await page.locator("#angle").fill(x);
      if (page.viewportSize().width > 850) await snap("bell-" + a, true);
      await page.locator("#ok").click();
      await page.waitForFunction(() => !busy);
    };
    const solve = async (a, x) => {
      await act(a);
      await page.locator("#solve input").fill(x);
      await page.locator("#solve button").click();
      await page.waitForFunction(() => !busy);
    };
    const end = async (name) =>
      page.getByRole("heading", { name, exact: true }).waitFor();
    await page.goto(
      "http://127.0.0.1:" + (process.env.BELL_PORT || "18747") + "/",
    );
    await end("第十三声铃");
    await page.waitForTimeout(900);
    await snap("bell-title");
    await ui("classic");
    await page.waitForFunction(
      () => document.querySelector("#score").currentTime > 0,
    );
    await page
      .locator("pre")
      .getByText(/outside/)
      .waitFor();
    await page.locator("#line input").fill("go south");
    await page.locator("#line button").click();
    await page
      .locator("pre")
      .getByText(/tool kit/i)
      .waitFor();
    await snap("bell-classic", true);
    await ui("close");
    const score = page.locator("#score");
    assert.equal(await score.evaluate((s) => s.loop), true);
    await page.locator("#music").click();
    assert.equal(await score.evaluate((s) => s.paused), true);
    await ui("settings");
    await page.locator("#volume").fill("35");
    await snap("bell-settings", true);
    await page.getByRole("button", { name: "完成" }).click();
    await page.waitForFunction(() => !document.querySelector("#score").paused);
    await ui("start");
    await end("积雪校门");
    await page.locator(".letter").waitFor();
    await snap("bell-letter");
    await dial("photo", "73");
    const next = async (action) =>
      assert.equal(await page.locator(".hot").getAttribute("data-act"), action);
    await next("record");
    await act("theater");
    await next("retry");
    await snap("bell-dark", true);
    await act("retry");
    await seq("tools record hold hold hold");
    await next("rewind");
    await snap("bell-record", true);
    await act("rewind");
    await next("theater");
    await snap("bell-lab");
    await ui("map");
    await page.locator('[aria-current="location"]').waitFor();
    await snap("bell-map", true);
    assert.equal(
      await page.locator('[aria-current="location"]').innerText(),
      "物理实验室",
    );
    await ui("close");
    await page.reload();
    await ui("resume");
    await end("物理实验室");
    assert.equal(await score.evaluate((s) => s.volume), 0.35);
    await act("theater");
    await next("lens");
    const scene = await page.locator("#sky").boundingBox();
    assert.ok(
      scene.x <= 0 &&
        scene.y <= 0 &&
        scene.x + scene.width >= 1366 &&
        scene.y + scene.height >= 768,
    );
    await page.locator(".echo-view.powered").waitFor();
    await snap("bell-echo");
    await dial("lens", "135");
    await next("freeze");
    await act("freeze");
    await end("校园咖啡馆");
    await snap("bell-cafe", true);
    await solve("drawer", "13");
    await seq("repair hall archive");
    await dial("mirror", "45");
    await act("open");
    await end("检票口");
    await solve("safe", "2347");
    await ui("journal");
    await page
      .getByText(/第二封信/)
      .first()
      .waitFor();
    await snap("bell-journal", true);
    await ui("close");
    await act("deduce");
    await ui("wrong");
    assert.match(await page.locator("#reason").innerText(), /第四拍/);
    await snap("bell-deduce", true);
    await ui("right");
    await solve("name", "林澈");
    await end("散场");
    await snap("bell-end", true);
    await seq("again wait wait wait stay");
    await ui("accept-stay");
    await end("值夜人");
    await seq(
      "again record wait wait wait hold rewind platform wait wait board",
    );
    await ui("accept-board");
    await end("末班车");
    await snap("bell-train", true);
    await page.setViewportSize({ width: 390, height: 844 });
    await act("again");
    await snap("bell-mobile");
    await ui("home");
    await snap("bell-title-mobile");
    assert.equal(
      await page.evaluate(() => document.body.scrollWidth <= innerWidth),
      true,
    );
    await ui("start");
    await ui("new");
    await end("积雪校门");
    await dial("photo", "73");
    await seq("record hold hold hold rewind theater");
    await snap("bell-echo-mobile");
    await dial("lens", "135");
    await act("freeze");
    await seq("record wait wait hold hold rewind");
    await page.reload();
    await ui("resume");
    await end("校园咖啡馆");
    await seq("hall archive");
    await dial("mirror", "45");
    await act("open");
    await end("检票口");
    // 存档不是 JSON 时，仍应能回到标题开始新的一局。
    await page.evaluate(() => localStorage.setItem("bell.story.2", "{"));
    await page.reload();
    await end("第十三声铃");
    assert.equal(await page.locator('[data-ui="resume"]').count(), 0);
    await ui("start");
    await end("积雪校门");
    assert.deepEqual(errors, []);
    console.log("Verified classic, save/load and 3 endings");
  } finally {
    await browser.close();
  }
})().catch((e) => {
  console.error(e);
  process.exitCode = 1;
});
