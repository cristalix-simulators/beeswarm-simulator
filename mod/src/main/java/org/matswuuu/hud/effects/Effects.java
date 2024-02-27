package org.matswuuu.hud.effects;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.val;
import org.matswuuu.hud.effects.Effect;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Effects {
    private static final Map<String, Effect> effects = new ConcurrentHashMap<>();
    private static final CarvedRectangle effectRectangle = (CarvedRectangle) new CarvedRectangle(2)
        .setOriginAndAlign(Relative.TOP_LEFT)
        .setPos(new V3(5, 5))
        .setColor(Palette.BLACK.alpha(0.62));

    public static void addEffect(ModTransfer data) {
        val ability = data.readString();
        val texture = data.readString();
        val amount = data.readInt();
        val duration = data.readDouble();

        effects.computeIfPresent(ability, (k, v) -> {
            val text = (Text) v.getImage().getChilds().get(0);
            text.setValue(String.valueOf(amount));

            val progressBar = v.getProgressBar();
            progressBar.setTimer((long) (duration * 1_000L));
            return v;
        });

        effects.computeIfAbsent(ability, k -> {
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

            val rl = ResourceLocation.of("minecraft", "mcpatcher/cit/" + texture + ".png");
            val count = effectRectangle.getChildCount();

            val image = (Image) new Image(rl)
                    .setSize(new V3(35, 35))
                    .setPos(new V3(5 + count * 40, 5))
                    .setOriginAndAlign(Relative.TOP_LEFT)
                    .addChild(text, progressBar);

            progressBar.setTimer((long) (duration * 1_000L));

            effectRectangle.addChild(image);
            effectRectangle.setSize(new V3(5 + 40 * (count + 1), 45));

            return new Effect(image, progressBar, ability);
        });

        if (!Overlay.get().getChilds().contains(effectRectangle)) Overlay.add(effectRectangle);
    }

    public static void removeEffect(ModTransfer data) {
        val dataAbility = data.readString();

        val iterator = effects.entrySet().iterator();
        while (iterator.hasNext()) {
            val element = iterator.next().getValue();
            val ability = element.getAbility();

            if (ability.equals(dataAbility)) {
                iterator.remove();
                effectRectangle.removeChild(element.getImage());

                val count = effectRectangle.getChildCount();
                effectRectangle.setSize(new V3(5 + 40 * count, 45));

                for (int i = 0; i < count; i++) {
                    val child = effectRectangle.getChilds().get(i);
                    child.setPos(new V3(5 + i * 40, 5));
                }

                if (count == 0) Overlay.remove(effectRectangle);
            }
        }
    }
}
