package dev.matswuuu.beeswarm.mod.input.bind;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.utils.CooldownUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.input.KeyPress;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BindManager implements Manager {

    Collection<Bind> binds = new HashSet<>();
    Map<String, Integer> cache = new HashMap<>();

    private void registerAllBinds() {
        val beanInjector = BeanInjector.getInstance();
        beanInjector.get(BindManager.class)
                .register(beanInjector.getAll(Bind.class));
    }

    private void pressBind(int key) {
        binds.stream()
                .filter(v -> getKey(v) == key)
                .findFirst()
                .ifPresent(bind ->
                        CooldownUtil.execute(String.format("key-press-%s", key), bind::onPress, 500)
                );
    }

    private void updateBinds() {
        var requireUpdate = false;
        for (val bind : binds) {
            val key = getKey(bind);
            val description = bind.getDescription();

            if (cache.getOrDefault(description, -1) != key) {
                requireUpdate = true;
                cache.put(description, key);
                bind.onKeyBindingChange(key);
            }
        }

        if (requireUpdate) {
            ModTransferManager.get().send(MessageChannel.PLAYER_BINDS_UPDATE, cache);
        }
    }

    public int getKey(Bind bind) {
        val settingsManager = Enginex.getClientApi().settingsManager();
        val binding = settingsManager.getBindingByName(bind.getDescription());
        return binding == null ? bind.getDefaultKey() : binding.getKeyCode();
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
            this.binds.add(bind);
            if (settingsManager.getBindingByName(bind.getDescription()) == null) {
                settingsManager.registerBinding(bind.buildKeyBinding());
            }
        }
    }

}
