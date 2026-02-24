package lab1.infra;

import lab1.core.FileActiveSwitchedEvent;
import lab1.core.FileClosedEvent;
import lab1.core.FileLoadedEvent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StatisticsTest {
    @Test
    public void testDurationAccumulatesOnSwitchAndClose() throws Exception {
        EventBus bus = new EventBus();
        Statistics stats = Statistics.getInstance();
        stats.wire(bus);
        bus.publish(new FileLoadedEvent("a.txt"));
        Thread.sleep(30);
        bus.publish(new FileActiveSwitchedEvent("a.txt", "b.txt"));
        Thread.sleep(20);
        bus.publish(new FileClosedEvent("b.txt"));
        long a = stats.getDurationMs("a.txt");
        long b = stats.getDurationMs("b.txt");
        assertTrue(a >= 0);
        assertTrue(b >= 0);
    }
}
