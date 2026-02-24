package lab1.infra;

import lab1.core.FileActiveSwitchedEvent;
import lab1.core.FileClosedEvent;
import lab1.core.FileLoadedEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * 会话级统计：记录每个文件的累计活动时长。
 */
public class Statistics {
    private static final Statistics INSTANCE = new Statistics();
    private final Map<String, Long> durationsMs = new HashMap<>();
    private String active;
    private long activeStartedNs;

    public static Statistics getInstance() { return INSTANCE; }

    public void wire(EventBus bus) {
        bus.subscribe(FileLoadedEvent.class, this::onLoaded);
        bus.subscribe(FileClosedEvent.class, this::onClosed);
        bus.subscribe(FileActiveSwitchedEvent.class, this::onSwitched);
    }

    private void onLoaded(FileLoadedEvent e) {
        switchActive(e.getPath());
    }

    private void onClosed(FileClosedEvent e) {
        // 停止计时并重置时长
        stopActiveIf(e.getPath());
        durationsMs.remove(e.getPath());
    }

    private void onSwitched(FileActiveSwitchedEvent e) {
        if (e.getToFile() != null) switchActive(e.getToFile());
    }

    private void switchActive(String file) {
        long now = System.nanoTime();
        if (active != null) {
            long delta = now - activeStartedNs;
            durationsMs.put(active, durationsMs.getOrDefault(active, 0L) + delta / 1_000_000);
        }
        active = file;
        activeStartedNs = now;
    }

    private void stopActiveIf(String file) {
        long now = System.nanoTime();
        if (active != null && active.equals(file)) {
            long delta = now - activeStartedNs;
            durationsMs.put(active, durationsMs.getOrDefault(active, 0L) + delta / 1_000_000);
            active = null;
            activeStartedNs = 0L;
        }
    }

    public long getDurationMs(String file) {
        long ms = durationsMs.getOrDefault(file, 0L);
        // 若当前仍为活动文件，叠加至今的时长
        if (file != null && file.equals(active) && activeStartedNs != 0L) {
            long now = System.nanoTime();
            ms += (now - activeStartedNs) / 1_000_000;
        }
        return ms;
    }

    public String formatDuration(long ms) {
        long sec = ms / 1000;
        if (sec < 60) return sec + "秒";
        long min = sec / 60;
        if (min < 60) return min + "分钟";
        long hr = min / 60;
        if (hr < 24) return hr + "小时" + (min % 60) + "分钟";
        long day = hr / 24;
        return day + "天" + (hr % 24) + "小时";
    }
}
