package dev.matswuuu.beeswarm.mod.element.hud.bind.container;

import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HotBarContainer extends Container implements OverlayBindContainer {

    HorizontalLayout layout;

    public HotBarContainer() {
        layout = new HorizontalLayout(8)
                .setOriginAndAlign(Relative.BOTTOM);

        setSize(new V3(292, 80));
        setPosY(-4);
        setOriginAndAlign(Relative.BOTTOM);
        addChild(layout, createHealthBar());
    }

    private ProgressBar createHealthBar() {
        val healthBar = new ProgressBar(0, 0, Palette.RED)
                .setCarveSize(2)
                .setSize(new V3(292, 24))
                .setOriginAndAlign(Relative.TOP);
        healthBar.getTextElement().setShadow(true);

        healthBar.registerEvent(PreTickEvent.class, event -> {
            val player = Enginex.getPlayer();
            val health = player.getHealth();
            val maxHealth = player.getMaxHealth();
            val progress = health / maxHealth;

            healthBar.setProgress(progress);
            healthBar.getTextElement().setValue(
                    String.format("\uE19A %s/%s", (int) health, (int) maxHealth));
        });

        return healthBar;
    }

    @Override
    public Collection<OverlayBindElement> getBinds() {
        return layout.getChilds().stream()
                .map(e -> (OverlayBindElement) e)
                .collect(Collectors.toList());
    }

    @Override
    public void addBinds(OverlayBindElement... binds) {
        layout.addChild(binds);
    }

    @Override
    public void clearBinds() {
        layout.clearChilds();
    }

}
