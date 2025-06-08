package dev.matswuuu.beeswarm.mod.element.entity.enemy;

import dev.matswuuu.beeswarm.mod.event.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.utils.TimeFormatter;
import dev.matswuuu.beeswarm.util.TimeUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RespawnText extends VerticalLayout {

    String mobId;
    String world;
    long originalRespawn;

    Text text;

    @NonFinal
    long respawnCooldown;
    @NonFinal
    long timeCreated;

    public RespawnText(String mobId, String world, long originalRespawn) {
        this.mobId = mobId;
        this.world = world;
        this.originalRespawn = originalRespawn;
        this.respawnCooldown = originalRespawn;

        setInset(14);
        setScale(0.24);
        setOutline(16.65);
        setColor(Palette.WORLD_GREY);
        setOrigin(0.5, 0.5, 0.5);
        setWorldRenderDistance(16);

        text = new Text()
                .setPos(4, 0, -0.02)
                .setOriginAndAlign(Relative.CENTER);
        addChild(text);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(PreTransformEvent.class, event -> {
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            val rotation = new MutableV3(
                    -renderViewEntity.getPrevRotationPitch(),
                    renderViewEntity.getPrevRotationYaw()
            );

            if (Enginex.getGameSettings().isPlayerInThirdPersonView()) {
                rotation.add(0, 180, 0).multiply(-1, 1, 1);
            }

            setRotation(new V3(rotation));
        });
        registerEvent(PreTickEvent.class, event -> {
            val timeLeft = timeCreated + respawnCooldown - TimeUtil.millis();
            if (timeLeft <= 1_000) {
                setEnabled(false);
                return;
            }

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
        registerEvent(WorldChangeEvent.class, event -> setEnabled(event.getTo().equals(world)));
    }

    public void updateTime(float mobRespawnSpeed) {
        respawnCooldown = (long) (originalRespawn * (1 - mobRespawnSpeed));
    }

}
