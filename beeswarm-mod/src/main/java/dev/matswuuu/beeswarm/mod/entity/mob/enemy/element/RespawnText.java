package dev.matswuuu.beeswarm.mod.entity.mob.enemy.element;

import dev.matswuuu.beeswarm.mod.utils.TimeFormatter;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MutableV3;
import ru.cristalix.enginex.util.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RespawnText extends CarvedRectangle {

    String mobId;
    String world;

    @NonFinal
    int respawnCooldown;
    @NonFinal
    long timeCreated;

    public RespawnText(String mobId, String world, int respawnCooldown) {
        this.mobId = mobId;
        this.world = world;
        this.respawnCooldown = respawnCooldown;

        setCarveSize(0.5);
        setOrigin(0.5, 0.5, 0.5);
        setSize(30, 3, 0);
        setColor(Palette.BLACK.alpha(0.62));
        setPos(0, 110, 0);
        setWorldRenderDistance(16);
        setScale(1.8);

        val text = new Text()
                .setScale(0.16)
                .setPos(4, 0, -0.02)
                .setOriginAndAlign(Relative.CENTER);
        addChild(text);

        registerEvent(PreTransformEvent.class, event -> {
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            val rotation = new MutableV3(
                    -renderViewEntity.getPrevRotationPitch(),
                    renderViewEntity.getPrevRotationYaw()
            );

            if (Enginex.getGameSettings().getThirdPersonView() == 2)
                rotation.add(0, 180, 0).multiply(-1, 1, 1);

            setRotation(new V3(rotation));
        });
        registerEvent(PreTickEvent.class, event -> {
            val timeLeft = timeCreated + respawnCooldown - System.currentTimeMillis();
            val enabled = timeLeft > 1_000;
            setEnabled(enabled);
            if (!enabled) return;

            val stringTimeLeft = TimeFormatter.ofMilliseconds(timeLeft)
                    .with(TimeFormatter.TimeField.DAY)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            text.setValue(stringTimeLeft);

            val textSize = text.getSize();
            setSize(new V3(textSize.getX() + 8, textSize.getY() + 8, 0).multiply(0.16));
            setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
        });
    }

}
