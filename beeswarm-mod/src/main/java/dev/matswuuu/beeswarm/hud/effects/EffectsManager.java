package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsManager implements Manager {

    Map<String, EffectElement> effects = new HashMap<>();
    GridLayout layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 6, 4);

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:add_effect", this::add);
        modTransferManager.registerCollectionChannel("bss:remove_effect", String.class, this::remove);
    }

    @Override
    public void initialize() {
        layout.setOriginAndAlign(Relative.TOP_RIGHT)
                .setPos(new V3(-16, 16));
        Overlay.add(layout);
    }

    private void add(AdvancedByteBuf data) {
        val texturesSize = data.readInt();
        for (var i = 0; i < texturesSize; i++) {
            val textures = data.readMap(String.class, Integer.class);
            val start = data.readLong();
            val end = data.readLong();

            for (val e : textures.entrySet()) {
                val texture = e.getKey();
                val amount = e.getValue();

                if (effects.containsKey(texture)) {
                    effects.get(texture).setAmount(amount).setTime(start, end);
                } else {
                    val element = new EffectElement(texture, amount, start, end);
                    element.registerEvent(PreTickEvent.class, event -> {
                        if (element.isEnded()) remove(texture);
                    });

                    effects.put(texture, element);
                    layout.addChild(element);
                }
            }
        }
    }

    private void remove(String texture) {
        val effectElement = effects.remove(texture);
        if (effectElement != null)
            layout.removeChild(effectElement);
    }

    private void remove(Collection<String> textures) {
        for (val texture : textures)
            remove(texture);
    }

}
