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
    EffectsHud hud = new EffectsHud(this);

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:add_effect", this::addEffect);
        AdvancedModTransfer.registerChannel("bss:remove_effect", this::removeEffect);
    }

    private void addEffect(AdvancedModTransfer data) {
        val name = data.readString();
        val texture = data.readString();
        val amount = data.readInt();
        val duration = data.readDouble();

        if (effects.containsKey(name)) {
            val container = effects.get(name);
            container.setAmount(amount);
            hud.update(container);
        } else {
            val container = hud.add(name, texture, amount, duration);
            effects.put(name, container);
        }
    }

    private void removeEffect(AdvancedModTransfer data) {
        val name = data.readString();
        removeEffect(name);
    }

    public void removeEffect(String name) {
        val container = effects.remove(name);
        hud.remove(container);
    }
    
}
