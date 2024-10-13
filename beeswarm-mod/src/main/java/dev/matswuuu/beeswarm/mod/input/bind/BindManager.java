package dev.matswuuu.beeswarm.mod.input.bind;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.input.KeyPress;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.*;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BindManager implements Manager {

    Map<Integer, Bind> binds = new HashMap<>();
    Cache<Integer, Long> cooldownCache = CacheBuilder.newBuilder()
            .expireAfterWrite(500, TimeUnit.MILLISECONDS)
            .build();

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            val oldBinds = new HashSet<>(binds.values());
            binds.clear();

            for (val bind : oldBinds) {
                val settingsManager = Enginex.getClientApi().settingsManager();
                val key = settingsManager.getBindingByName(bind.getDescription()).getKeyCode();

                bind.onKeyBindingChange(key == 0 ? bind.getKeyBinding().getKeyCodeDefault() : key);
                binds.put(key, bind);
            }
        }, 0, 3, TimeUnit.SECONDS);

        Enginex.registerEvent(KeyPress.class, event -> {
            val key = event.getKey();
            if (!binds.containsKey(key)) return;

            if (cooldownCache.getIfPresent(key) == null) {
                cooldownCache.put(key, System.currentTimeMillis());
                binds.get(key).onPress();
            }
        });
    }

    @Override
    public void disable() {
        binds.clear();
    }

    public void register(Collection<? extends Bind> binds) {
        val settingsManager = Enginex.getClientApi().settingsManager();
        for (val bind : binds) {
            val key = bind.getKey();
            this.binds.put(key, bind);
            if (settingsManager.getBindingByName(bind.getDescription()) == null)
                settingsManager.registerBinding(bind.getKeyBinding());
        }
    }

}
