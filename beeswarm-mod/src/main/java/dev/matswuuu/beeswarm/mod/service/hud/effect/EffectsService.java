package dev.matswuuu.beeswarm.mod.service.hud.effect;

import dev.matswuuu.beeswarm.MessageChannel;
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
import org.checkerframework.checker.units.qual.A;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.event.component.SocialsUpdateStateEvent;
import gg.cristalix.enginex.render.context.type.Overlay;
import gg.cristalix.enginex.render.context.type.PostOverlay;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsService implements Manager {

    Map<String, EffectElement> effects = new HashMap<>();
    GridLayout layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 6, 4);

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.EFFECT_ADD,
                this::add
        );
        modTransferManager.registerChannel(
                MessageChannel.EFFECT_REMOVE,
                this::remove
        );
        modTransferManager.registerChannel(
                MessageChannel.EFFECT_UPDATE,
                this::update
        );
    }

    @Override
    public void initialize() {
        layout.setOriginAndAlign(Relative.TOP_RIGHT)
                .setPos(new V3(-16, 16));

        layout.registerEvent(SocialsUpdateStateEvent.class, event -> {
            val menuOpened = event.isMenuOpened();
            layout.setPos(menuOpened ? new V3(-80, 16) : new V3(-16, 16));
        });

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

}
