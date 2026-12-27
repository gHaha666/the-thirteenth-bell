"use strict";
const $ = (id) => document.getElementById(id);
const game = $("game"),
  box = $("box"),
  sky = $("sky");
const key = "bell.story.2",
  prefs = "bell.settings.2";
let settings = {
  music: true,
  volume: 60,
  sound: true,
  quality: 2,
  reduce: matchMedia("(prefers-reduced-motion: reduce)").matches,
};
let saved = [],
  historyLog = [],
  state = null,
  busy = false,
  audio,
  terminal = [],
  generation = 0;
// 读取存档时就可能需要显示错误提示，计时器要先于第一次 notify 初始化。
let timer;
try {
  Object.assign(settings, JSON.parse(localStorage.getItem(prefs)));
  const value = JSON.parse(localStorage.getItem(key));
  if (Array.isArray(value)) saved = value;
} catch {
  notify("本机存档不可用");
}
function save(k, v) {
  try {
    localStorage.setItem(k, JSON.stringify(v));
  } catch {
    notify("存档失败，请检查浏览器存储");
  }
}
function notify(message) {
  $("toast").textContent = message;
  clearTimeout(timer);
  timer = setTimeout(() => ($("toast").textContent = ""), 3400);
}
function apply() {
  $("music").textContent =
    "音乐 · " + (settings.music && settings.volume ? "开" : "关");
  $("music").setAttribute(
    "aria-pressed",
    String(!!(settings.music && settings.volume)),
  );
  document.body.classList.toggle("reduced", settings.reduce);
  $("audio").textContent = "音效 · " + (settings.sound ? "开" : "关");
}
// 浏览器需要一次主动点击，不能在加载标题画面时直接播放。
function playScore() {
  const score = $("score");
  score.volume = settings.volume / 100;
  if (!settings.music || !settings.volume || document.hidden) score.pause();
  else if (score.paused)
    score.play().catch((error) => {
      if (error.name !== "AbortError")
        notify("音乐暂时无法播放，点音乐按钮重试");
    });
}
document.addEventListener("visibilitychange", () => {
  if (document.hidden || navigator.userActivation?.hasBeenActive) playScore();
});
function ring(freq = 650, d = 0.18) {
  if (!settings.sound || !window.AudioContext) return;
  audio ||= new AudioContext();
  if (audio.state === "suspended") audio.resume();
  for (const partial of [1, 2.03, 3.96]) {
    const node = audio.createOscillator(),
      gain = audio.createGain(),
      t = audio.currentTime;
    node.frequency.value = freq * partial;
    gain.gain.setValueAtTime(0.046 / partial, t);
    gain.gain.exponentialRampToValueAtTime(0.0001, t + d / partial);
    node.connect(gain).connect(audio.destination);
    node.start();
    node.stop(t + d);
  }
}
const labels = {
  photo: "照亮旧相片",
  theater: "走进放映室",
  tools: "拿起工具箱",
  lens: "校准镜片",
  freeze: "定格影像",
  drawer: "检查抽屉",
  repair: "固定左镜",
  hall: "穿过后门",
  archive: "进入档案室",
  mirror: "校准右镜",
  open: "打开档案柜",
  safe: "打开密码箱",
  deduce: "核对证据",
  platform: "前往站台",
  stay: "替他压闸",
  board: "登上末班车",
  name: "写回姓名",
  record: "● 录制回声",
  rewind: "↶ 回卷",
  undo: "撤回一拍",
  cancel: "取消",
  retry: "回同步点",
  wait: "等待一拍",
  again: "重选结局",
};
const rooms = {
  snow: "积雪校门",
  lab: "物理实验室",
  theater: "旧放映室",
  cafe: "校园咖啡馆",
  hall: "雨廊",
  archive: "档案室",
  gate: "检票口",
  platform: "末班车站",
};
const chapter = ["", "雪夜归校", "被遗忘的名字", "第十三声铃"];
const tasks = {
  snow: "照片上空着一个位置，灯下似乎还有字迹。",
  lab: "给隔壁放映机供电。你一松手，电闸就会弹回。",
  theater: "连续两拍通电，先对准镜片，再定格。",
  cafe: "左镜需要有人扶住，另一面镜子在档案室。",
  hall: "沿着光线走到长廊尽头。",
  archive: "让两面镜子同时反光，再拉开柜门。",
  gate: "查明十三号的去向。车门只在第四拍开启。",
  platform: "让回声在第四拍压闸，同时登车。",
};
const endings = {
  train: [
    "末班车",
    "列车驶离校园，你在毕业照里找到了林澈。玻璃外，你留下的回声还在拍打车窗。",
  ],
  keeper: [
    "值夜人",
    "你按住闸杆，林澈跑上车。下一场雪落下时，值班室的相片里少了一个人。这一次，是你。",
  ],
  together: [
    "散场",
    "你把林澈的名字写回票根。两张车票重叠成一座桥。第十三声铃响过，再没有人需要留在这里。",
  ],
};
const hints = [
  [],
  [
    "放映机和电闸在不同房间，试试留下一个帮手。",
    "录制时每次拉闸只维持一拍。移动也需要一拍。",
    "回同步点，录制三次拉闸，回卷。进放映室、校准、立即定格。",
  ],
  [
    "左镜在咖啡馆，右镜在档案室。注意沿途移动的拍数。",
    "有工具箱可以固定左镜。留意抽屉和相片上的两个数字。",
    "录制四拍扶镜并回卷，走后门、进档案室、校准右镜、开柜。抽屉密码 13。",
  ],
  [
    "放映画面拍到了谁？对照档案里的改动。",
    "第四拍才检票。记录压闸，或自己留下。密码箱的提示藏在开场时间里。",
    "录四拍压闸并回卷，到站台等待两拍，再上车。或在检票口等待三拍并替他压闸。两封信可改写结局。",
  ],
];
const btn = (ui, text, cls = "") =>
  `<button class="${cls}" data-ui="${ui}">${text}</button>`;
const act = (a, cls = "", style = "") =>
  `<button id="${cls === "hot" ? "target" : a}" class="${cls}" data-act="${a}" style="${style}">${labels[a]}</button>`;
const has = (f) => state.facts.includes(f);
function popup(title, body) {
  $("sheet").innerHTML = `<h2 id="heading">${title}</h2>` + body;
  if (!box.open) box.showModal();
  box.scrollTop = 0;
}
function scene(place, lit = false) {
  sky.dataset.place = place;
  sky.className =
    (["lab", "theater", "cafe", "hall", "archive"].includes(place)
      ? "inside "
      : "") + (lit ? "lit" : "");
}
function home() {
  generation++;
  state = null;
  box.close();
  document.body.classList.remove("playing");
  scene("snow");
  game.innerHTML = `<section class="hero"><div class="eyebrow">THE THIRTEENTH BELL</div>
    <h1>第十三声铃</h1><p class="subtitle">钟声停下以后，谁还留在雪里？</p>
    <div class="menu">${saved.length ? btn("resume", "继续旅程") : ""}${btn("start", "新的旅程")}${btn("classic", "经典模式")}${btn("guide", "玩法说明")}</div></section>
    <footer><span>WORLD OF ZUUL　 /　 冬夜卷宗　 02</span><span>拾取记忆　·　回放时间　·　改写结局</span></footer>`;
}
async function request(path, lines) {
  const r = await fetch("/" + path, { method: "POST", body: lines.join("\n") });
  if (!r.ok) throw Error(String(r.status));
  return r.text();
}
// 只有服务端接受整段历史后才覆盖存档。离开当前页面后丢弃迟到的响应。
async function submit(next, action = "") {
  if (busy) return;
  const gen = generation;
  busy = true;
  try {
    const data = await request("story", next);
    if (gen !== generation) return;
    const [place, ch, facts, mode, tape, track, end, actions, note] =
      data.split("\n");
    state = {
      place,
      ch: +ch,
      facts: facts.split(","),
      rec: mode === "record",
      tape,
      track,
      end,
      actions: actions.split(","),
      note,
    };
    historyLog = next;
    saved = next;
    save(key, next);
    box.close();
    render();
    if (action === "rewind" || action === "retry") {
      if (!settings.reduce)
        sky.animate(
          [
            { filter: "brightness(2.4) saturate(.2)" },
            { filter: "brightness(1)" },
          ],
          { duration: 550 },
        );
      ring(192, 1);
    } else if (end || ["freeze", "open"].includes(action)) ring(330, 2.6);
  } catch {
    notify("操作未保存。请确认本地游戏仍在运行，或重新开始。");
  } finally {
    busy = false;
  }
}
function step(a) {
  if (!busy && state?.actions.includes(a)) submit([...historyLog, a], a);
}
const keyNames = { 0: "等", 1: "持", M: "移", A: "准", X: "断" };
function trackRow(title, s) {
  return (
    `<div class="track"><span>${title}</span>` +
    Array.from(
      { length: 6 },
      (_, i) =>
        `<button aria-label="第${i + 1}拍" data-ui="beat${i}" class="${s[i] === "1" ? "live" : s[i] === "X" ? "bad" : ""} ${i === state.track.length ? "now" : ""}">${keyNames[s[i]] || "0" + (i + 1)}</button>`,
    ).join("") +
    "</div>"
  );
}
function campusMap() {
  const routes = [
    ["snow", "lab", "theater"],
    ["cafe", "hall", "archive"],
    ["gate", "platform"],
  ];
  return (
    '<div class="routes">' +
    routes
      .map(
        (route, i) =>
          "<small>0" +
          (i + 1) +
          "　" +
          chapter[i + 1] +
          "</small><ol>" +
          route
            .map(
              (room) =>
                "<li " +
                (room === state.place ? 'aria-current="location"' : "") +
                ">" +
                rooms[room] +
                "</li>",
            )
            .join("") +
          "</ol>",
      )
      .join("") +
    "</div>"
  );
}
// 只提示下一步，不替玩家执行动作，也允许尝试其他拍序。
function firstLesson({ place, rec, tape, track, actions }) {
  const i = track.length;
  if (rec) {
    if (track.slice(1, 3).includes("0"))
      return ["undo", "第二、三拍都得拉住电闸。撤回到等待之前，再拉闸。"];
    if (i >= 3) return ["rewind", "录好了。点「回卷」，让过去的你留下拉闸。"];
    return [
      "hold",
      i
        ? "再拉 " + (3 - i) + " 拍。每点一次就记下一拍，不用长按。"
        : "先点三次「拉闸一拍」。走到隔壁、校准、定格各用一拍。",
    ];
  }
  if (place === "lab") {
    if (!tape)
      return ["record", "电闸一松手就断电。点「录制回声」，让过去的你帮忙。"];
    if (tape.slice(i + 1, i + 3) === "11")
      return ["theater", "过去的你会照着录音行动。现在去隔壁，别再录一次。"];
    if (i) return ["retry", "已经错过出发的拍子。点「回同步点」从第一拍重试。"];
    return ["record", "去隔壁要一拍，接着需要两拍电。重新录制，连续拉闸三次。"];
  }
  if (track.endsWith("X"))
    return [
      "retry",
      "第 " + i + " 拍同步失败。回同步点后检查第二、三拍，校准后马上定格。",
    ];
  if (actions.includes("freeze") && track.endsWith("A") && tape[i] === "1")
    return ["freeze", "镜片已对准。趁电闸还拉着，马上定格影像。"];
  if (actions.includes("lens") && tape.slice(i, i + 2) === "11")
    return ["lens", "灯亮了！先校准镜片，下一拍马上定格。"];
  return [
    "retry",
    !tape
      ? "放映机没电。回同步点，在实验室录下拉闸的动作。"
      : "第 " +
        i +
        " 拍后无法连续完成校准和定格。回同步点，检查录音或出发时间。",
  ];
}
// 录制时展示刚写入的那一拍，回放时展示下一步将同时发生的动作。
function echoView(active) {
  const { rec, track, tape } = state;
  const beat = rec ? track.length : track.length + 1;
  if (beat > 6) return "";
  const label = rec ? "正在录制" : "过去的我";
  const move = active
    ? "拉住电闸"
    : (rec ? track.at(-1) : tape[beat - 1]) === "0"
      ? "等待"
      : "松开电闸";
  return `<aside class="echo-view ${active ? "powered" : ""}" aria-live="polite">
    <svg viewBox="0 0 124 86" aria-hidden="true">
      <path d="M6 78H118M92 18V5H120" opacity=".45"/>
      <rect x="81" y="18" width="24" height="50" rx="3"/>
      <circle cx="93" cy="27" r="3" class="lamp"/>
      <circle cx="38" cy="21" r="10" fill="currentColor" opacity=".7"/>
      <path d="M18 77L22 46Q38 24 52 46L55 77Z" fill="currentColor" opacity=".28"/>
      <path d="M48 44L64 ${active ? 62 : 46}L77 ${active ? 56 : 34}L93 45" stroke-width="5"/>
    </svg><div><small>${label} · 实验室</small>${beat ? "第 " + beat + " 拍　" + move : "准备拉闸"}</div></aside>`;
}
function render() {
  const { place, ch, rec, tape, track, end, actions, note } = state;
  document.body.classList.add("playing");
  const active = rec
    ? track.endsWith("1")
    : tape[track.length] === "1" || (has("fixed") && ch === 2);
  scene(place, active);
  if (end) {
    const [title, text] = endings[end];
    game.innerHTML = `<section class="hero end"><small>终章　/　${Object.keys(endings).indexOf(end) + 1}　·　03</small><h2>${title}</h2><p>${text}</p>${act("again")} ${btn("home", "返回标题")}</section>`;
    return;
  }
  labels.hold = ["", "拉闸一拍", "扶镜一拍", "压闸一拍"][ch];
  const helper = ["", "实验室电闸", "左镜", "检票闸机"][ch];
  const spot = {
    snow: ["photo", 73, 53],
    lab: ["record", 54, 48],
    theater: ["lens", 62, 40],
    cafe: ["record", 82, 34],
    archive: ["mirror", 22, 46],
    hall: ["archive", 62, 46],
    gate: ["safe", 34, 55],
    platform: ["board", 69, 42],
  }[place];
  let hot = rec ? "hold" : spot[0];
  const lesson = ["lab", "theater"].includes(place) ? firstLesson(state) : null;
  if (lesson) hot = lesson[0];
  if (!actions.includes(hot))
    hot = actions.find((a) => !["wait", "retry"].includes(a));
  const deckButtons = ["record", "retry", "wait", "undo", "rewind", "cancel"];
  game.innerHTML = `<div class="scene"><div class="location"><small>第${["", "一", "二", "三"][ch]}章　 /　 ${chapter[ch]}</small>
  <h2>${rooms[place]}</h2><p>${rec ? "正在录制，回卷后再去另一端操作。" : tasks[place]}</p>
  ${place === "snow" ? '<aside class="letter"><small>毕业十年后　·　未署名的信</small><p>“还记得毕业那天，坐在你旁边的人吗？”</p><p>我翻出毕业照。身旁只剩一把空椅子。可我记得，那天有人把一张车票塞进了我手里。</p><p>我连夜赶回母校。门卫室还亮着灯，桌上压着同一张照片。</p></aside>' : ""}</div>
  ${hot ? act(hot, "hot", "--hx:" + spot[1] + "%;--hy:" + spot[2] + "%") : ""}
  ${lesson && (rec || tape) ? echoView(active) : ""}
  <section class="controls"><div><p class="note" role="status">${lesson ? lesson[1] : note}</p>
  <div class="row actions">${actions
    .filter((a) => !deckButtons.includes(a))
    .map((a) => act(a))
    .join("")}
  ${btn("journal", "手帐")}${btn("map", "地图")}${btn("hint", "提示")}${btn("home", "标题")}</div></div>
  ${
    place === "snow"
      ? ""
      : `<div class="deck"><div class="row"><small class="${rec ? "rec" : ""}">${rec ? "● 录制中" : "◈ 回声"}　${track.length} / 6</small>
  <span class="signal">${track.length === 6 ? "本轮结束，请回卷或重试" : helper + (active ? " · 接通" : " · 未接通")}</span></div>
  ${trackRow("回声", tape)}${trackRow(rec ? "录制" : "现在", track)}
  <div class="row">${deckButtons
    .filter((a) => actions.includes(a))
    .map((a) => act(a, a === "rewind" ? "primary" : ""))
    .join("")}</div></div>`
  }</section></div>`;
}
// 拖动滑块只更新近景，按确认才把一次操作写入历史。
function dial(a) {
  const photo = a === "photo",
    goal = photo ? 73 : a === "lens" ? 135 : 45;
  popup(
    photo ? "台灯下的毕业照" : "调整反射角",
    `<p>${photo ? "拖动灯光，找出隐形的座位号。" : "把光束转到 " + goal + "°，再确认。调整本身不耗拍。"}</p>
    ${photo ? '<div class="photo"><strong id="mark">13</strong></div>' : '<div class="lens"></div>'}
    <input aria-label="调节位置" type="range" id="angle" min="0" max="${photo ? 100 : 180}" step="${photo ? 1 : 15}" value="0">
    <output id="val"></output><p><button id="ok" class="primary">${photo ? "取下票根" : "确认对准"}</button></p>`,
  );
  const adjust = () => {
    let x = Number($("angle").value),
      diff = Math.abs(x - goal);
    if (photo) {
      $("mark").style.opacity = Math.max(0, 1 - diff / 18);
      $("mark").parentElement.style.setProperty("--lamp", x + "%");
    } else document.querySelector(".lens").style.setProperty("--a", x + "deg");
    $("ok").disabled = diff > (photo ? 6 : 0);
    $("val").textContent = photo
      ? $("ok").disabled
        ? "光斑位置 " + x + "%"
        : "13 号。票背写着：去实验室，给隔壁的放映机通电。"
      : x + "°";
  };
  $("angle").oninput = adjust;
  adjust();
  $("ok").onclick = () => step(a);
}
function solve(a) {
  const [title, clue, answer] = {
    drawer: ["黄铜抽屉", "两位数字。密码是校门口票根上的座位号。", "13"],
    safe: ["值班员的密码箱", "四位数字。钟声响起前，一直停在哪里？", "2347"],
    name: [
      "写回车票",
      "写下第二封信里的名字，送两个人离开。此操作通向隐藏结局。",
      "林澈",
    ],
  }[a];
  popup(
    title,
    `<p>${clue}</p><form id="solve"><input required maxlength="8" aria-label="答案" autocomplete="off"><button class="primary">确认</button></form><p id="reason"></p>`,
  );
  $("solve").onsubmit = (e) => {
    e.preventDefault();
    if (e.target.elements[0].value.trim() === answer) step(a);
    else $("reason").textContent = "没有反应。再看看时间和手帐。";
  };
  $("solve").elements[0].focus();
}
function action(a) {
  if (["photo", "lens", "mirror"].includes(a)) return dial(a);
  if (["safe", "drawer", "name"].includes(a)) return solve(a);
  if (a === "deduce") {
    popup(
      "谁没有上车？",
      "<p>票根 · 十三号已订座<br>胶卷 · 十三号走下车，回到检票处<br>名单 · 十三号亲笔划去了自己的名字</p>" +
        btn("wrong", "有人偷走了车票") +
        btn("right", "他选择留下替别人开闸") +
        '<p id="reason"></p>',
    );
    return;
  }
  if (["stay", "board"].includes(a) && state.track.length === 3) {
    popup(
      "第四拍 · 最后的选择",
      "<p>" +
        (a === "stay"
          ? "压住闸机，送林澈离开。你会留在这里。"
          : "把闸机交给回声，独自登车。") +
        "</p>" +
        btn("accept-" + a, "确定") +
        btn("close", "再想一想"),
    );
    return;
  }
  step(a);
}

let hintLevel = 0;
async function classic() {
  terminal = [];
  popup(
    "经典模式 · World of Zuul",
    '<pre id="text"></pre><form id="line"><input autocomplete="off" placeholder="help" aria-label="命令"><button>执行</button></form>',
  );
  async function update() {
    const text = $("text");
    try {
      text.textContent = await request("classic", terminal);
      text.scrollTop = text.scrollHeight;
    } catch {
      text.textContent = "连接失败，请重开经典模式。";
    }
  }
  $("line").onsubmit = async (e) => {
    e.preventDefault();
    const field = e.target.elements[0];
    if (field.disabled) return;
    terminal.push(field.value);
    field.value = "";
    field.disabled = true;
    await update();
    if (terminal.at(-1).trim().toLowerCase() === "quit") {
      box.close();
      return;
    }
    field.disabled = false;
    field.focus();
  };
  await update();
  $("line")?.elements[0].focus();
}
function ui(id) {
  if (id.startsWith("accept-")) return step(id.slice(7));
  if (id.startsWith("beat")) {
    const i = +id.slice(4);
    const desc = {
      1: "维持机关",
      0: "等待",
      M: "移动",
      A: "对准",
      X: "同步失败",
    };
    return popup(
      "第 " + (i + 1) + " 拍",
      `<p>回声　${desc[state.tape[i]] || "无动作"}</p><p>${state.rec ? "录制" : "现在"}　${desc[state.track[i]] || "未执行"}</p>`,
    );
  }
  switch (id) {
    case "close":
      box.close();
      break;
    case "home":
      home();
      break;
    case "resume":
      submit(saved);
      break;
    case "start":
      if (saved.length)
        popup(
          "重新开始",
          "<p>将覆盖当前旅程的自动存档。</p>" +
            btn("new", "确认开始") +
            btn("close", "取消"),
        );
      else submit([]);
      break;
    case "new":
      submit([]);
      break;
    case "classic":
      classic();
      break;
    case "guide":
      popup(
        "夜行指南",
        "<p>点击场景中的光标或下方动作。按 Ctrl + K 搜索操作，Esc 退出近景。进度自动保存在当前浏览器。</p><p>在同步点录制六拍以内的动作，再回卷。每个「持」让过去的你维持机关一拍，空白拍没有效果。</p><p>移动、等待和机关操作各耗一拍。按时间格查看两地动作。中断后回到同步点，可以沿用上一次回声。</p>" +
          btn("close", "明白了", "primary"),
      );
      break;
    case "map":
      popup(
        "校园手绘图",
        campusMap() +
          `<p>所在位置　${rooms[state.place]}<br>沿线移动一站耗一拍。回到同步点会重置本轮拍数。</p>` +
          btn("guide", "查看规则"),
      );
      break;
    case "journal":
      popup(
        "随身手帐",
        `<small>背包　 ${has("tools") ? "3" : "0"} / 5 kg</small><p>${has("tools") ? "工具箱 · 可固定左镜" : has("fixed") ? "工具箱已用于镜架" : "背包空着"}</p>` +
          state.facts
            .map(
              (f) =>
                ({
                  ticket: "车票 · 座位号 13，背面有两个名字的压痕。",
                  film: "影像 · 十三号走下车，朝检票处折返。",
                  list: "名单 · 十三号亲笔划去了自己。",
                  letter: "第一封信 · 名字写在票背。别相信最后一版名单。",
                  second: "第二封信 · 我叫林澈。第十三声铃是留给我们两个人的。",
                  truth: "推论 · 林澈是那个替别人开闸的人。",
                })[f],
            )
            .filter(Boolean)
            .map((x) => "<p>" + x + "</p>")
            .join("") +
          btn("map", "查看地图"),
      );
      break;
    case "settings":
      popup(
        "画面与声音",
        `<label>背景音乐 <output id="level">${settings.music ? settings.volume : 0}%</output><input type="range" id="volume" min="0" max="100" value="${settings.music ? settings.volume : 0}"></label>
      <label><input id="sound" type="checkbox" ${settings.sound ? "checked" : ""}> 机关与界面音效</label>
      <label><input type="checkbox" id="reduce" ${settings.reduce ? "checked" : ""}> 减弱动态效果</label>
      <label>粒子密度 <input type="range" min="0" max="2" value="${settings.quality}" id="quality"></label>` +
          btn("close", "完成"),
      );
      $("volume").oninput = () => {
        settings.volume = +$("volume").value;
        settings.music = settings.volume > 0;
        $("level").textContent = settings.volume + "%";
        apply();
        playScore();
        save(prefs, settings);
      };
      $("sheet").onchange = () => {
        if (!$("sound")) return;
        settings = {
          ...settings,
          sound: $("sound").checked,
          reduce: $("reduce").checked,
          quality: +$("quality").value,
        };
        save(prefs, settings);
        apply();
      };
      break;
    case "hint":
      hintLevel = 0;
      showHint();
      break;
    case "more":
      hintLevel++;
      showHint();
      break;
    case "wrong":
      $("reason").textContent = "名单是本人亲笔改动，想想第四拍需要谁。";
      break;
    case "right":
      step("deduce");
      break;
  }
}
function showHint() {
  if (state.place === "snow")
    return popup("灯下的字", "<p>点亮照片，拖动滑块到约 73% 的位置。</p>");
  popup(
    "线索　" + (hintLevel + 1) + " / 3",
    "<p>" +
      hints[state.ch][hintLevel] +
      "</p>" +
      (hintLevel < 2 ? btn("more", "再提示一点") : "") +
      btn("close", "继续调查"),
  );
}
document.addEventListener("click", (e) => {
  const b = e.target.closest("button");
  if (!b || busy) return;
  if (b.id === "music") {
    settings.music = !settings.music;
    if (!settings.volume) settings.volume = 60;
    apply();
    save(prefs, settings);
  }
  playScore();
  if (b.id === "audio") {
    settings.sound = !settings.sound;
    apply();
    save(prefs, settings);
  }
  ring(b.dataset.act === "hold" ? 285 : 720);
  if (b.dataset.ui) ui(b.dataset.ui);
  if (b.dataset.act) {
    box.close();
    action(b.dataset.act);
  }
});
document.addEventListener("keydown", (e) => {
  if (box.open || !state || busy) return;
  if (e.key === "Escape") home();
  if (e.ctrlKey && e.key.toLowerCase() === "k") {
    e.preventDefault();
    popup(
      "当前动作",
      '<input id="query" placeholder="动作名称 / command"><p id="results"></p>',
    );
    const q = $("query");
    q.focus();
    q.oninput = () => {
      $("results").innerHTML =
        state.actions
          .filter((a) => (a + labels[a]).includes(q.value.trim().toLowerCase()))
          .map((a) => act(a))
          .join("") || "没有匹配的动作";
    };
    q.oninput();
    q.onkeydown = (e) => {
      if (e.key === "Enter") $("results").querySelector("button")?.click();
    };
  }
});
document.addEventListener("pointermove", (e) => {
  if (settings.reduce || e.pointerType === "touch") return;
  sky.style.setProperty("--x", (0.5 - e.clientX / innerWidth) * 12 + "px");
  sky.style.setProperty("--y", (0.5 - e.clientY / innerHeight) * 10 + "px");
});
const canvas = $("dust"),
  ctx = canvas.getContext("2d");
const particles = Array.from({ length: 220 }, () => [
  Math.random(),
  Math.random(),
  Math.random(),
]);
function resize() {
  canvas.width = innerWidth;
  canvas.height = innerHeight;
}
let last = 0;
function snow(t) {
  requestAnimationFrame(snow);
  const dt = Math.min(50, t - last);
  if (dt < 1000 / (settings.quality === 2 ? 65 : 32)) return;
  last = t;
  ctx.clearRect(0, 0, canvas.width, canvas.height);
  if (settings.reduce || !settings.quality) return;
  let interior = sky.classList.contains("inside");
  for (let i = 0; i < (interior ? 22 : 100) * settings.quality; i++) {
    const p = particles[i],
      z = p[2];
    p[1] =
      (p[1] +
        (dt * (0.018 + z * 0.074) * (interior ? 0.13 : 1)) / canvas.height) %
      1;
    p[0] =
      (1 + p[0] + (Math.cos(t / 2400 + i) * dt * 0.015) / canvas.width) % 1;
    ctx.fillStyle = interior ? "#ffdc9c" : "#f1faff";
    ctx.globalAlpha = 0.1 + z * 0.65;
    ctx.beginPath();
    ctx.arc(
      p[0] * canvas.width,
      p[1] * canvas.height,
      0.45 + z * z * 1.7,
      0,
      Math.PI * 2,
    );
    ctx.fill();
  }
}
window.addEventListener("resize", resize);
resize();
apply();
home();
requestAnimationFrame(snow);
