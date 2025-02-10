package dev.matswuuu.beeswarm.mod.input.bind;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.input.KeyPress;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BindManager implements Manager {

    private static final int NONE_KEY = -1;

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
            cooldownCache.put(key, TimeUtil.millis());
            binds.get(key).onPress();
        }
    }

    private void updateBinds() {
        val oldBinds = new HashSet<>(binds.values());
        binds.clear();

        for (val bind : oldBinds) {
            val key = getKey(bind);
            bind.onKeyBindingChange(key == NONE_KEY ? bind.getKeyBinding().getKeyCodeDefault() : key);
            binds.put(key, bind);
        }
    }

    public int getKey(Bind bind) {
        val settingsManager = Enginex.getClientApi().settingsManager();
        val binding = settingsManager.getBindingByName(bind.getDescription());
        return binding == null ? NONE_KEY : binding.getKeyCode();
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
            if (settingsManager.getBindingByName(bind.getDescription()) == null) {
                settingsManager.registerBinding(bind.getKeyBinding());
            }
        }
    }

}
