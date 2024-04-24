package org.matswuuu.events;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventPriority;
import org.matswuuu.utils.annotations.Manager;
import org.reflections.Reflections;

import javax.inject.Singleton;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventManager {

    Map<Class<? extends AbstractEvent>, Map<EventPriority, Set<Handler>>> handlers = new HashMap<>();

    @Inject
    public EventManager() {
        val reflections = new Reflections("org.matswuuu");

        val classes = reflections.getMethodsAnnotatedWith(CustomEventHandler.class);
        for (val c : classes) {
            val eventClass = c.getParameters()[0].getType();
            val annotation = c.getAnnotation(CustomEventHandler.class);
            val priority = annotation.priority();
            val targetClass = annotation.targetClass();

            handlers.computeIfAbsent(eventClass, _ -> new HashMap<>())
        }
    }

}
