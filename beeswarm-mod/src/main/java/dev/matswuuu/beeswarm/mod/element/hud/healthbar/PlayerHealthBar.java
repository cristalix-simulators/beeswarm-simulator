package dev.matswuuu.beeswarm.mod.element.hud.healthbar;

import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class PlayerHealthBar extends ProgressBar {

    public PlayerHealthBar() {
        super(0, 0, Palette.RED);
        setCarveSize(2);
        setSize(new V3(292, 24));
        setOriginAndAlign(Relative.TOP);

        val textElement = getTextElement();
        textElement.setShadow(true);

        registerEvent(PreTickEvent.class, event -> {
            val player = Enginex.getPlayer();
            val health = player.getHealth();
            val maxHealth = player.getMaxHealth();
            val progress = health / maxHealth;

            setProgress(progress);
            textElement.setValue(
                    String.format("\uE19A %s/%s", (int) health, (int) maxHealth));
        });
    }

}
