package org.matswuuu.hud.effects;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsManager {
    Map<String, EffectContainer> effects = new HashMap<>();
    EffectsHud hud = new EffectsHud();

    public EffectsManager() {
        ModTransfer.registerChannel("bss:add_effect", this::addEffect);
        ModTransfer.registerChannel("bss:remove_effect", this::removeEffect);
    }

    private void addEffect(ModTransfer data) {
        val name = data.readString();
        val amount = data.readInt();
        val duration = data.readDouble();

        val container = new EffectContainer(name, amount, duration);

        if (effects.containsKey(name)) hud.update(container);
        else {
            hud.add(container);
            effects.put(name, container);
        }
    }

    private void removeEffect(ModTransfer data) {
        val name = data.readString();

        effects.remove(name);
        hud.remove(container);
    }
}
