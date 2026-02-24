package lab1.infra;

import lab1.core.DomainEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class EventBus {
    private final Map<Class<? extends DomainEvent>, List<Consumer<DomainEvent>>> handlers = new ConcurrentHashMap<>();

    public <T extends DomainEvent> void subscribe(Class<T> type, Consumer<T> handler) {
        handlers.computeIfAbsent(type, k -> new ArrayList<>())
                .add((Consumer<DomainEvent>) handler);
    }

    public void publish(DomainEvent event) {
        List<Consumer<DomainEvent>> list = handlers.get(event.getClass());
        if (list == null) return;
        for (Consumer<DomainEvent> h : list) {
            try {
                h.accept(event);
            } catch (Exception ignored) {
            }
        }
    }
}
