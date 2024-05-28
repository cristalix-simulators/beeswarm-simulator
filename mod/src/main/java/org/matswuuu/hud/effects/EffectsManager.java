package org.matswuuu.hud.effects;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsManager implements InitializableManager {

    Map<String, EffectContainer> effects = new HashMap<>();
    EffectsHud hud = new EffectsHud();

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:add_effect", this::addEffect);
        AdvancedModTransfer.registerChannel("bss:add_effects", this::addEffects);
        AdvancedModTransfer.registerChannel("bss:remove_effect", this::removeEffect);
    }

    private void addEffect(AdvancedModTransfer data) {
        val name = data.readString();
        val texture = data.readString();
        val amount = data.readInt();
        val start = data.readLong();
        val end = data.readLong();
        AdvancedTextureManager.load(texture, texture);

        if (effects.containsKey(texture)) {
            val container = effects.get(texture);
            container.add(name, amount, start, end);
        } else {
            removeEffect(name);

            val container = hud.add(texture);
            container.add(name, amount, start, end);
            effects.put(texture, container);
        }
    }

    private void addEffects(AdvancedModTransfer data) {
        val name = data.readString();
        val amount = data.readInt();
        val start = data.readLong();
        val end = data.readLong();

        removeEffect(name);

        while (data.isReadable()) {
            val texture = data.readString();

            if (effects.containsKey(texture)) {
                val container = effects.get(texture);
                container.add(name, amount, start, end);
            } else {
                val container = hud.add(texture);
                container.add(name, amount, start, end);
                effects.put(texture, container);
            }
        }
    }

    private void removeEffect(AdvancedModTransfer data) {
        val name = data.readString();
        removeEffect(name);
    }

    private void removeEffect(String name) {
        val iterator = effects.values().iterator();

        while (iterator.hasNext()) {
            val container = iterator.next();
            container.remove(name);

            if (container.getSimilar().isEmpty()) {
                hud.remove(container);
                iterator.remove();
            }
        }
    }

}
