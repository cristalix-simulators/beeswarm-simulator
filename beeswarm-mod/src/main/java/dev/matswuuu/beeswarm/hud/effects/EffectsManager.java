package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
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

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsManager implements Manager {

    Map<String, EffectElement> effects = new HashMap<>();

    @NonFinal
    GridLayout layout;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:add_effect", this::add);
        modTransferManager.registerCollectionChannel("bss:remove_effect", String.class, this::remove);
    }

    @Override
    public void initialize() {
        layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 6, 5)
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .setPos(new V3(-5, 5))
                .setEnabled(false);

        Overlay.add(layout);
    }

    private void add(AdvancedByteBuf data) {
        if (!layout.isEnabled()) layout.setEnabled(true);

        val j = data.readInt();
        for (int i = 0; i < j; i++) {
            val textures = data.readStringList();
            val amount = data.readInt();
            val start = data.readLong();
            val end = data.readLong();
            for (val texture : textures)
                effects.put(texture, new EffectElement(texture, amount, start, end));
        }
    }

    private void remove(Collection<String> textures) {
        for (val texture : textures) {
            val effectElement = effects.remove(texture);
            if (effectElement != null)
                layout.removeChild(effectElement).setEnabled(!layout.getChilds().isEmpty());
        }
    }

}
