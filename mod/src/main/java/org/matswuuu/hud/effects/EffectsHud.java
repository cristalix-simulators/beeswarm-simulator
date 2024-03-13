package org.matswuuu.hud.effects;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsHud {
    EffectsManager effectsManager;

    AbstractElement effectRectangle = new CarvedRectangle(2)
            .setOriginAndAlign(Relative.TOP_LEFT)
            .setPos(new V3(5, 5))
            .setColor(Palette.BLACK.alpha(0.62))
            .setEnabled(false);

    public EffectsHud(EffectsManager effectsManager) {
        this.effectsManager = effectsManager;

        Overlay.add(effectRectangle);
    }

    public void add(EffectContainer container) {
        if (!effectRectangle.isEnabled())
            effectRectangle.setEnabled(true);

        val name = container.getName();
        val texture = container.getTexture();
        val amount = container.getAmount();
        val duration = container.getDuration();

        val text = (Text) new Text(String.valueOf(amount))
                .setSize(new V3(15, 15))
                .setPos(new V3(10, 10))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val progressBar = (ProgressBar) new ProgressBar(1.0)
                .setCarveSize(0)
                .setSize(new V3(35, 35))
                .setOriginAndAlign(Relative.CENTER)
                .setColor(new Color(0, 0, 0, 0))
                .setRotation(new V3(0.0, 0.0, -90.0));
        progressBar.getBar().setOutline(2.0).setColor(Palette.WHITE.alpha(0.3));
        progressBar.onTimerTick((p, i) -> {
            if (i == 0) effectsManager.removeEffect(name);
        });

        val rl = ResourceLocation.of("minecraft", "mcpatcher/cit/" + texture + ".png");
        val count = effectRectangle.getChildCount();

        val image = (Image) new Image(rl)
                .setSize(new V3(35, 35))
                .setPos(new V3(5 + count * 40, 5))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(text, progressBar);

        progressBar.setTimer((long) (duration * 1_000));

        effectRectangle.addChild(image);
        effectRectangle.setSize(new V3(5 + 40 * (count + 1), 45));

        container.setText(text);
        container.setProgressBar(progressBar);
        container.setImage(image);
    }

    public void remove(EffectContainer container) {
        effectRectangle.removeChild(container.getImage());

        val count = effectRectangle.getChildCount();
        effectRectangle.setSize(new V3(5 + 40 * count, 45));

        for (int i = 0; i < count; i++) {
            val child = effectRectangle.getChilds().get(i);
            child.setPos(new V3(5 + i * 40, 5));
        }

        if (effectRectangle.getChildCount() == 0)
            effectRectangle.setEnabled(false);
    }

    public void update(EffectContainer container) {
        val amount = String.valueOf(container.getAmount());
        container.getText().setValue(amount);

        val duration = (long) (container.getDuration() * 1_000L);
        container.getProgressBar().setTimer(duration);
    }
}
