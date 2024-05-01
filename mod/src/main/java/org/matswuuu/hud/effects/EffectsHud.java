package org.matswuuu.hud.effects;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.*;

import java.util.ArrayList;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsHud {

    EffectsManager effectsManager;

    AbstractElement flex = new Flex(LayoutPriority.HORIZONTAL, 500, 5, 5)
            .setOriginAndAlign(Relative.TOP_LEFT)
            .setPos(new V3(5, 5))
            .setEnabled(false);

    public EffectsHud(EffectsManager effectsManager) {
        this.effectsManager = effectsManager;

        Overlay.add(flex);
    }

    public void add(EffectContainer container) {
        if (!flex.isEnabled())
            flex.setEnabled(true);

        val name = container.getName();
        val texture = container.getTexture();
        val amount = container.getAmount();
        val duration = container.getDuration();

        val text = (Text) new Text(String.valueOf(amount))
                .setSize(new V3(15, 15))
                .setPos(new V3(10, 10))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val progressBar = (ProgressBar) new ProgressBar(1)
                .setCarveSize(0)
                .setSize(new V3(38, 38))
                .setOriginAndAlign(Relative.CENTER)
                .setColor(new Color(0, 0, 0, 0))
                .setRotation(new V3(0, 0, -90));

        progressBar.getBar()
                .setCarveSize(1.5)
                .setOutline(1)
                .setColor(Palette.WHITE.alpha(0.3));

        progressBar.onTimerTick((p, i) -> {
            if (i == 0) effectsManager.removeEffect(name);
        });
        progressBar.setTimer((long) (duration * 1_000));

        val rl = ResourceLocation.of("minecraft", "mcpatcher/cit/" + texture + ".png");
        val image = (Image) new Image(rl)
                .setSize(new V3(35, 35))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(text, progressBar);
        image.onPreRender(e -> {
            val time = (int) (progressBar.getTimerEnd() - System.currentTimeMillis()) / 1_000;
            val d = new TooltipData(new ArrayList<String>(), Enginex.formatSeconds(time), Palette.GREEN_LIGHT.getColor());

            e.setTooltip(d);
        });

        val bgRectangle = new CarvedRectangle(2, 0)
                .setSize(new V3(45, 45))
                .setColor(Palette.BLACK.alpha(0.62))
                .addChild(image);

        flex.addChild(bgRectangle);

        container.setText(text);
        container.setProgressBar(progressBar);
        container.setBgRectangle(bgRectangle);
    }

    public void remove(EffectContainer container) {
        flex.removeChild(container.getBgRectangle());

        if (flex.getChildCount() == 0)
            flex.setEnabled(false);
    }

    public void update(EffectContainer container) {
        val amount = String.valueOf(container.getAmount());
        container.getText().setValue(amount);

        val duration = (long) (container.getDuration() * 1_000L);
        container.getProgressBar().setTimer(duration);
    }

}
