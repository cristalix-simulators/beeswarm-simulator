package dev.matswuuu.beeswarm.mod.service.hud.effect;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.effect.EffectElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsService implements Manager {

    Map<String, EffectElement> effects = new HashMap<>();
    GridLayout layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 6, 4);

    @NonFinal
    boolean wasCategoryOpened;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.EFFECT_ADD,
                this::add
        );
        modTransferManager.registerChannel(
                ModTransferChannel.EFFECT_REMOVE,
                this::remove
        );
        modTransferManager.registerChannel(
                ModTransferChannel.EFFECT_UPDATE,
                this::update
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
        val texture = data.readString();
        var startTime = data.readLong();
        val current = System.currentTimeMillis();
        startTime = current - startTime < 6_000 ? current : startTime;
        val duration = data.readDouble();
        val localizedNames = data.readStringList();
        val characteristics = data.readStringList();


        if (effects.containsKey(texture)) {
            val element = effects.get(texture);
            element.setAmount(element.getAmount() + 1)
                    .setLocalizedNames(localizedNames)
                    .setCharacteristics(characteristics)
                    .setDuration(duration);
        } else {
            val element = EffectElement.builder()
                    .texture(texture)
                    .startTime(startTime)
                    .duration(duration)
                    .build()
                    .setLocalizedNames(localizedNames)
                    .setCharacteristics(characteristics);

            effects.put(texture, element);
            layout.addChild(element);
        }
    }

    private void remove(AdvancedByteBuf data) {
        val texture = data.readString();
        val effectElement = effects.get(texture);
        if (effectElement == null) return;

        effectElement.setStartTime(data.readLong())
                .setDuration(data.readDouble())
                .setLocalizedNames(data.readStringList())
                .setCharacteristics(data.readStringList());

        effectElement.setAmount(effectElement.getAmount() - 1);
        if (effectElement.getAmount() <= 0) {
            effects.remove(texture);
            PostOverlay.remove(effectElement.getEffectTooltip());
            layout.removeChild(effectElement);
        }
    }

    private void update(AdvancedByteBuf data) {
        val effectElement = effects.get(data.readString());

        if (effectElement != null) {
            effectElement.setStartTime(data.readLong())
                    .setDuration(data.readDouble());
        }
    }

    private void moveLayout(AdvancedByteBuf data) {
        val layoutPos = layout.getPos();
        val defaultPos = new V3(-16, 16);

        val opened = data.readBoolean();
        val openedPos = new V3(-16, 78);

        val duration = 0.13;
        val function = EasingFunc.EASE_OUT_CIRC;

        if (layoutPos.equals(defaultPos) && opened) {
            Animation.play(layout, "open", duration, function, (e, progress) ->
                    layout.setPos(openedPos.multiply(progress).add(0, 16, 0).setX(-16)));
        } else if (!opened) {
            Animation.play(layout, "open", duration, function, (e, progress) ->
                    layout.setPos(openedPos.multiply(1 - progress).add(0, 16, 0).setX(-16)));
        }

        val categoryOpened = data.readBoolean();
        val categoryOpenedPos = new V3(-386, 78);

        if (!layoutPos.equals(categoryOpenedPos) && categoryOpened) {
            layout.setPos(openedPos);
            Animation.play(layout, "open", duration, function, (e, progress) ->
                    layout.setPos(categoryOpenedPos.multiply(progress).add(openedPos).add(-16, 16, 0).setY(94)));
        } else if (!categoryOpened && wasCategoryOpened) {
            if (opened) {
                Animation.play(layout, "open", duration, function, (e, progress) ->
                        layout.setPos(categoryOpenedPos.multiply(1 - progress).add(openedPos.getX(), 0, 0).setY(94)));
            } else {
                Animation.play(layout, "open", duration, function, (e, progress) ->
                        layout.setPos(categoryOpenedPos.multiply(1 - progress).add(-16, 16, 0)));
            }
        }

        this.wasCategoryOpened = categoryOpened;
    }

}
