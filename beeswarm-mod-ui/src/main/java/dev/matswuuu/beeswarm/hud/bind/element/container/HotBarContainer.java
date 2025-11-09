package dev.matswuuu.beeswarm.hud.bind.element.container;

import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.hud.PassiveAbilityElement;
import dev.matswuuu.beeswarm.hud.PlayerHealthBar;
import dev.matswuuu.beeswarm.hud.bind.element.OverlayBindElement;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;

import java.util.Collection;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HotBarContainer extends VerticalLayout implements OverlayBindContainer {

    HorizontalLayout passiveLayout;
    HorizontalLayout bindLayout;

    public HotBarContainer() {
        passiveLayout = new HorizontalLayout()
                .setSpacing(10)
                .setOriginAndAlign(Relative.LEFT);
        val healthBar = new PlayerHealthBar();
        bindLayout = new HorizontalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.BOTTOM);

        setSpacing(8);
        setPos(new V3(0, -4));
        setOriginAndAlign(Relative.BOTTOM);
        addChild(passiveLayout, healthBar, bindLayout);
    }

    @Override
    public Collection<OverlayBindElement> getBinds() {
        return bindLayout.getChildren().stream()
                .map(e -> (OverlayBindElement) e)
                .collect(Collectors.toList());
    }

    @Override
    public void addBinds(OverlayBindElement... binds) {
        bindLayout.addChild(binds);
    }

    @Override
    public void clearBinds() {
        bindLayout.clearChildren();
    }

    public void addPassiveAbility(PassiveAbilityElement element) {
        val previousElement = passiveLayout.getElementById(element.getId());
        passiveLayout.removeChild(previousElement);
        passiveLayout.addChild(element);
    }

    public void removePassiveAbility(PassiveAbility passiveAbility) {
        val element = passiveLayout.getElementById(passiveAbility.name());
        passiveLayout.removeChild(element);
    }

}
