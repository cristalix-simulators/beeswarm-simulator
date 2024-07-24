package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsManager implements Manager {

    Map<String, EffectElement> effects = new HashMap<>();

    @NonFinal
    GridLayout layout;
// todo: do
    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:add_effect", EffectElement.class, this::add);
//        modTransferManager.registerChannel("bss:add_effects", this::addEffects);
        modTransferManager.registerChannel("bss:remove_effect", String.class, this::remove);
    }

    @Override
    public void initialize() {
        layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 6, 5)
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .setPos(new V3(-5, 5))
                .setEnabled(false);

        Overlay.add(layout);
    }

    private void add(EffectElement effectElement) {
        if (!layout.isEnabled()) layout.setEnabled(true);

        effects.put(effectElement.getName(), effectElement);
    }

    private void remove(String name) {
        val effectElement = effects.remove(name);
        if (effectElement != null)
            layout.removeChild(effectElement).setEnabled(!layout.getChilds().isEmpty());
    }

}
