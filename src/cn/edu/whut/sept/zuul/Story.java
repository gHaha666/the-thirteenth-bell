package cn.edu.whut.sept.zuul;

import java.util.LinkedHashSet;
import java.util.Set;

/** 三章共用的六拍机关。每局只接受动作代码，浏览器不能直接写入进度。 */
public final class Story {
    /** 已取得的线索和永久改动。 */
    private final Set<String> facts = new LinkedHashSet<>();
    /** 当前地点，前三章的同步点分别是 lab、cafe 和 gate。 */
    private String room = "snow";
    /** 录制模式不消耗随身物品。 */
    private boolean recording;
    /** 上一次确认的磁带，1 表示维持机关。 */
    private String tape = "";
    /** 本轮轨道。0 等待，1 维持，M 移动，A 对准，X 失败。 */
    private String track = "";
    /** 当前机关是否已对齐。 */
    private boolean aligned;
    /** 动作反馈，返回给显示端。 */
    private String note = "午夜前，校门外只剩你一个人。";
    /** 结局代码，空值代表仍在游戏中。 */
    private String ending = "";

    /** 从校门开始调查。 */
    public Story() {
    }

    /**
     * 判断当前章节。
     * @return 1 至 3
     */
    public int chapter() {
        return facts.contains("list") ? 3 : facts.contains("film") ? 2 : 1;
    }

    /**
     * 找出本章的起始位置。
     * @return 同步点
     */
    private String anchor() {
        return chapter() == 1 ? "lab" : chapter() == 2 ? "cafe" : "gate";
    }

    /**
     * 查看指定拍能否触发另一端的机关。
     * @param index 从零开始的拍数
     * @return 有回声或卡扣在维持机关
     */
    private boolean powered(int index) {
        return (chapter() == 2 && facts.contains("fixed"))
                || (index < tape.length() && tape.charAt(index) == '1');
    }

    /**
     * 根据现场生成动作列表，包括时间控制项。
     * @return 可执行的动作集合
     */
    public Set<String> actions() {
        Set<String> a = new LinkedHashSet<>();
        if (!ending.isEmpty()) {
            a.add("again");
            return a;
        }
        if (room.equals("snow")) {
            a.add("photo");
            return a;
        }
        if (room.equals(anchor())) {
            a.add(recording ? "cancel" : "record");
        }
        if (recording) {
            if (track.length() < 6) {
                a.add("hold");
                a.add("wait");
            }
            if (!track.isEmpty()) {
                a.add("rewind");
                a.add("undo");
            }
            return a;
        }
        a.add("retry");
        if (track.length() == 6) {
            return a;
        }
        a.add("wait");
        switch (room) {
            case "lab":
                a.add("theater");
                if (!facts.contains("tools")) {
                    a.add("tools");
                }
                break;
            case "theater":
                a.add(aligned ? "freeze" : "lens");
                break;
            case "cafe":
                if (!facts.contains("letter")) {
                    a.add("drawer");
                }
                if (!facts.contains("fixed") && facts.contains("tools")) {
                    a.add("repair");
                }
                a.add("hall");
                break;
            case "hall":
                a.add("archive");
                break;
            case "archive":
                a.add(aligned ? "open" : "mirror");
                break;
            case "gate":
                if (!facts.contains("second")) {
                    a.add("safe");
                }
                if (!facts.contains("truth")) {
                    a.add("deduce");
                } else {
                    a.add("platform");
                    a.add("stay");
                    if (facts.contains("letter") && facts.contains("second")) {
                        a.add("name");
                    }
                }
                break;
            case "platform":
                a.add("board");
                break;
            default:
                throw new IllegalStateException(room);
        }
        return a;
    }

    /** 回到同步点，已确认的证据不会随时间回退。 */
    private void reset() {
        track = "";
        room = anchor();
        aligned = false;
        recording = false;
    }

    /**
     * 进入下一章，清除上一处机关的录音。
     * @param fact 新证据
     * @param message 本章结论
     */
    private void advance(String fact, String message) {
        facts.add(fact);
        tape = "";
        reset();
        note = message;
    }

    /**
     * 处理一个动作。移动、等待和有效机关操作各用一拍。
     * @param action 已确认的动作
     * @throws IllegalArgumentException 非法或不可用动作
     */
    public void act(String action) {
        if (!actions().contains(action)) {
            throw new IllegalArgumentException(action);
        }
        // 界面从第一拍计数，磁带从下标 0 读取。移动也会占用这一拍。
        int beat = track.length() + 1;
        boolean power = powered(beat - 1);
        switch (action) {
            case "photo":
                advance("ticket", "票根背面写着：下次铃响，别跟着我。去放映室。");
                return;
            case "record":
                reset();
                recording = true;
                note = "每点一次维持一拍。录完后回卷，过去的你会留在这里。";
                return;
            case "hold":
                track += "1";
                note = "第 " + beat + " 拍已录下，机关保持开启。";
                return;
            case "undo":
                track = track.substring(0, track.length() - 1);
                note = "已撤回最后一拍。";
                return;
            case "rewind":
                // 只有确认回卷才替换旧录音。取消重录时仍能用上一条磁带。
                tape = track;
                reset();
                note = "时间回卷。沿着灯光走，另一端由回声接手。";
                return;
            case "again":
                ending = "";
                // 终局前保留证据和录音，可以重新选择。
                reset();
                note = "你回到了最后一次检票之前。";
                return;
            case "cancel":
            case "retry":
                reset();
                note = "已回到同步点，原来的录音仍在。";
                return;
            case "tools":
                facts.add(action);
                note = "收好工具箱。三公斤的重量，也许能省下一段录音。";
                return;
            case "drawer":
                facts.add("letter");
                note = "第一封信：名字写在票背。别相信最后一版名单。";
                return;
            case "repair":
                facts.add("fixed");
                facts.remove("tools");
                note = "工具箱留在镜架上，左镜从现在起不会偏转。";
                return;
            case "safe":
                facts.add("second");
                note = "第二封信：我叫林澈。第十三声铃是留给我们两个人的。";
                return;
            case "deduce":
                facts.add("truth");
                note = "林澈主动划掉了自己。要让一个人离开，第四拍必须有人压住闸机。";
                return;
            case "name":
                ending = "together";
                return;
            case "wait":
                track += "0";
                note = "第 " + beat + " 拍，静候。";
                return;
            case "hall":
            case "archive":
            case "theater":
            case "platform":
                room = action;
                track += "M";
                note = "第 " + beat + " 拍，" + (power ? "远端的机关正在运转。" : "没有听到回声。");
                return;
            case "stay":
            case "board":
                if (beat == 4 && (action.equals("stay") || power)) {
                    ending = action.equals("stay") ? "keeper" : "train";
                    return;
                }
                note = beat == 4 ? "第四拍无人压闸。回到同步点重新录制。" : "车门只在第四拍开启。";
                track += "X";
                return;
            default:
                operate(action, power, beat);
        }
    }

    /**
     * 投影和双镜都要求连续两拍同步。
     * @param action 机关操作
     * @param power 远端是否激活
     * @param beat 当前拍
     */
    private void operate(String action, boolean power, int beat) {
        // 对准后插入等待会打断连续两拍，即使远端一直通电也必须重来。
        if (!power || (!track.endsWith("A") && aligned)) {
            aligned = false;
            track += "X";
            note = "第 " + beat + " 拍同步中断。请检查回声，连续两拍完成对准和确认。";
        } else if (!aligned) {
            aligned = true;
            track += "A";
            note = "已对准。下一拍立刻确认，不要等待。";
        } else if (action.equals("freeze")) {
            advance("film", "定格的画面里，十三号乘客下车走进了咖啡馆。");
        } else {
            advance("list", "名单上，十三号的名字被划去。检票台旁还有一只密码箱。");
        }
    }

    /**
     * 输出显示端按换行拆分的快照。即使某项为空也保留所在行。
     * @return 依次为地点、章节、证据、模式、磁带、轨道、结局、可用动作和提示
     */
    public String snapshot() {
        return String.join("\n", room, Integer.toString(chapter()), String.join(",", facts),
                recording ? "record" : "play", tape, track, ending, String.join(",", actions()), note);
    }
}
