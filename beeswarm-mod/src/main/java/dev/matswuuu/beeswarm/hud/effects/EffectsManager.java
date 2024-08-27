package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.GridLayout;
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
        modTransferManager.registerChannel(
                ModTransferChannel.EFFECT_ADD, this::add
        );
        modTransferManager.registerChannel(
                ModTransferChannel.EFFECT_REMOVE, this::remove
        );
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
            val texture = data.readString();
            val amount = data.readInt();
            val start = data.readLong();
            val end = data.readLong();

            if (effects.containsKey(texture)) {
                var element = effects.get(texture);
                element.setAmount(element.getAmount() + amount).setTime(start, end);
            } else {
                val element = new EffectElement(texture, amount, start, end);
                element.registerEvent(PreTickEvent.class, event -> {
                    if (element.isEnded()) remove(texture, amount);
                });

                effects.put(texture, element);
                layout.addChild(element);
            }
        }
    }

    private void remove(String texture, int amount) {
        val effectElement = effects.get(texture);
        if (effectElement == null) return;

        effectElement.setAmount(effectElement.getAmount() - amount);
        if (effectElement.getAmount() <= 0) {
            effects.remove(texture);
            layout.removeChild(effectElement);
        }
    }

    private void remove(AdvancedByteBuf data) {
        val texture = data.readString();
        val amount = data.readInt();
        remove(texture, amount);
    }

}
