package dev.matswuuu.beeswarm.hud.effect;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.hud.PassiveAbilityElement;
import dev.matswuuu.beeswarm.hud.effect.element.EffectElement;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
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
@RequiredArgsConstructor
public class EffectsService implements Manager {

    Map<String, EffectElement> effects = new HashMap<>();
    GridLayout layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 6, 4);

    QuestService questService;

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
        layout.registerEvent(LayoutRescaleEvent.class, event -> {
            val y = layout.getChildCount() > 0 ? layout.getSize().getY() + 14: 0;
            questService.getHudLayout().setPosY(16 + y);
        });

        Overlay.add(layout);
    }

    private void addElement(AbstractElement<?> element) {
        layout.addChild(element);

        val children = new ArrayList<>(layout.getChildren());
        children.sort(Comparator.comparing(v -> v instanceof PassiveAbilityElement ? 1 : 0));
        layout.clearChildren();
        layout.addChild(children);
    }

    private void removeElement(AbstractElement<?> element) {
        layout.removeChild(element);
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
            val element = new EffectElement(texture)
                    .setStart(startTime)
                    .setDuration(duration)
                    .setDuration(duration)
                    .setLocalizedNames(localizedNames)
                    .setCharacteristics(characteristics);

            effects.put(texture, element);
            addElement(element);
        }
    }

    private void remove(AdvancedByteBuf data) {
        val texture = data.readString();
        val effectElement = effects.get(texture);
        if (effectElement == null) return;

        effectElement.setStart(data.readLong())
                .setDuration(data.readDouble())
                .setLocalizedNames(data.readStringList())
                .setCharacteristics(data.readStringList());

        effectElement.setAmount(effectElement.getAmount() - 1);
        if (effectElement.getAmount() <= 0) {
            effects.remove(texture);
            PostOverlay.remove(effectElement.getEffectTooltip().getElement());
            removeElement(effectElement);
        }
    }

    private void update(AdvancedByteBuf data) {
        val effectElement = effects.get(data.readString());

        if (effectElement != null) {
            effectElement.setStart(data.readLong())
                    .setDuration(data.readDouble());
        }
    }

    public void addPassiveAbility(PassiveAbilityElement element) {
        val previousElement = layout.getElementById(element.getId());
        removeElement(previousElement);
        addElement(element);
    }

    public void removePassiveAbility(PassiveAbility passiveAbility) {
        val element = layout.getElementById(passiveAbility.name());
        removeElement(element);
    }

}
