package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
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

    @NonFinal
    boolean wasCategoryOpened;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.EFFECT_ADD, this::add
        );
        modTransferManager.registerChannel(
                ModTransferChannel.EFFECT_REMOVE,
                String.class, texture -> remove(texture, 1)
        );
        modTransferManager.registerChannel(
                "socials:state",
                this::moveLayout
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
            val localizedName = data.readString();
            val amount = data.readInt();
            var startTime = data.readLong();
            startTime = startTime < 3 ? System.currentTimeMillis() : startTime;
            val duration = data.readDouble();
            val characteristics = data.readStringList();

            if (effects.containsKey(texture)) {
                var element = effects.get(texture);
                element.setAmount(element.getAmount() + amount).setDuration(duration);
            } else {
                val element = EffectElement.builder()
                        .texture(texture)
                        .localizedName(localizedName)
                        .amount(amount)
                        .startTime(startTime)
                        .duration(duration)
                        .characteristics(characteristics)
                        .build();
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

    private void moveLayout(AdvancedByteBuf data) {
        val layoutPos = layout.getPos();
        val defaultPos = new V3(-16, 16);

        val opened = data.readBoolean();
        val openedPos = new V3(-16, 78);

        if (layoutPos.equals(defaultPos) && opened) {
            Animation.play(layout, "open", 0.2, (e, progress) ->
                    layout.setPos(openedPos.multiply(progress).add(0, 16, 0).setX(-16)));
        } else if (!opened) {
            Animation.play(layout, "open", 0.2, (e, progress) ->
                    layout.setPos(openedPos.multiply(1 - progress).add(0, 16, 0).setX(-16)));
        }

        val categoryOpened = data.readBoolean();
        val categoryOpenedPos = new V3(-386, 78);

        if (!layoutPos.equals(categoryOpenedPos) && categoryOpened) {
            layout.setPos(openedPos);
            Animation.play(layout, "open", 0.2, (e, progress) ->
                    layout.setPos(categoryOpenedPos.multiply(progress).add(openedPos).add(-16, 16, 0).setY(94)));
        } else if (!categoryOpened && wasCategoryOpened) {
            if (opened) {
                Animation.play(layout, "open", 0.2, (e, progress) ->
                        layout.setPos(categoryOpenedPos.multiply(1 - progress).add(openedPos).add(0, 16, 0)));
            } else {
                Animation.play(layout, "open", 0.2, (e, progress) ->
                        layout.setPos(categoryOpenedPos.multiply(1 - progress).add(-16, 16, 0)));
            }
        }

        this.wasCategoryOpened = categoryOpened;
    }

}
