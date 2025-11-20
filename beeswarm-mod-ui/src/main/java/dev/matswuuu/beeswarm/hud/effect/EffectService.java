package dev.matswuuu.beeswarm.hud.effect;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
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
import gg.cristalix.enginex.event.tick.PreTickEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.event.component.SocialsUpdateStateEvent;
import gg.cristalix.enginex.render.context.type.Overlay;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EffectService implements Manager {

    Map<String, EffectElement> effects = new HashMap<>();
    GridLayout layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 6, 4);

    QuestService questService;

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

    public void addEffect(EffectContainer effect) {
        val texture = effect.getTexture();
        val element = effects.computeIfAbsent(texture, k -> new EffectElement(texture));
        element.addEffect(effect);
        addElement(element);
    }

    public void removeEffect(UUID effectId) {
        effects.values().removeIf(element -> {
            val hasEffect = element.getEffects().stream()
                    .anyMatch(e -> e.getId().equals(effectId));
            if (!hasEffect) return false;

            element.removeEffect(effectId);
            if (element.getEffects().isEmpty()) {
                removeElement(element);
                return true;
            } else {
                return false;
            }
        });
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
