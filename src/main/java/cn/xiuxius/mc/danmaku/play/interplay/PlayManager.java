package cn.xiuxius.mc.danmaku.play.interplay;

import java.util.*;

/**
 * 玩法管理器。
 * <p>
 * 负责注册玩法、管理运行时开关状态。
 */
public class PlayManager {

    private final Map<String, Play> plays = new LinkedHashMap<>();
    private final Map<String, Boolean> enabledStates = new HashMap<>();

    /** 注册玩法，默认启用 */
    public void register(Play play) {
        plays.put(play.getName(), play);
        enabledStates.putIfAbsent(play.getName(), true);
    }

    public Play getPlay(String name) {
        return plays.get(name);
    }

    public Collection<Play> getAllPlays() {
        return Collections.unmodifiableCollection(plays.values());
    }

    public boolean isEnabled(String name) {
        return enabledStates.getOrDefault(name, false);
    }

    public void setEnabled(String name, boolean enabled) {
        if (plays.containsKey(name)) {
            enabledStates.put(name, enabled);
        }
    }

    public void setAllEnabled(boolean enabled) {
        enabledStates.replaceAll((k, v) -> enabled);
    }

    public void reset() {
        enabledStates.replaceAll((k, v) -> true);
    }
}
