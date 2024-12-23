package dev.matswuuu.beeswarm.mod.input.bind;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModInitializedEvent;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.input.KeyPress;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.timer.data.CancellableTask;
import ru.cristalix.enginex.timer.data.ScheduledTask;

import java.util.*;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BindManager implements Manager {

    Map<Integer, Bind> binds = new HashMap<>();
    Cache<Integer, Long> cooldownCache = CacheBuilder.newBuilder()
            .expireAfterWrite(500, TimeUnit.MILLISECONDS)
            .build();

    private void registerAllBinds() {
        val beanInjector = BeanInjector.getInstance();
        beanInjector.get(BindManager.class)
                .register(beanInjector.getAll(Bind.class));
    }

    private void pressBind(int key) {
        if (!binds.containsKey(key)) return;

        if (cooldownCache.getIfPresent(key) == null) {
            cooldownCache.put(key, System.currentTimeMillis());
            binds.get(key).onPress();
        }
    }

    private void updateBinds() {
        val oldBinds = new HashSet<>(binds.values());
        binds.clear();

        for (val bind : oldBinds) {
            val settingsManager = Enginex.getClientApi().settingsManager();
            val binding = settingsManager.getBindingByName(bind.getDescription());
            if (binding == null) continue;

            val key = binding.getKeyCode();
            bind.onKeyBindingChange(key == 0 ? bind.getKeyBinding().getKeyCodeDefault() : key);
            binds.put(key, bind);
        }
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(KeyPress.class, event -> pressBind(event.getKey()));
    }

    @Override
    public void initialize() {
        Enginex.getTimerManager().every(1, self -> updateBinds());
    }

    @Override
    public void syncInitialize() {
        registerAllBinds();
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
