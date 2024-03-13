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
    EffectsHud hud = new EffectsHud(this);

    public EffectsManager() {
        ModTransfer.registerChannel("bss:add_effect", this::addEffect);
        ModTransfer.registerChannel("bss:remove_effect", this::removeEffect);
    }

    private void addEffect(ModTransfer data) {
        val name = data.readString();
        val texture = data.readString();
        val amount = data.readInt();
        val duration = data.readDouble();

        if (effects.containsKey(name))
            hud.update(effects.get(name));
        else {
            val container = new EffectContainer(name, texture, amount, duration);

            hud.add(container);
            effects.put(name, container);
        }
    }

    private void removeEffect(ModTransfer data) {
        val name = data.readString();
        removeEffect(name);
    }

    public void removeEffect(String name) {
        val container = effects.get(name);

        effects.remove(name);
        hud.remove(container);
    }
}
