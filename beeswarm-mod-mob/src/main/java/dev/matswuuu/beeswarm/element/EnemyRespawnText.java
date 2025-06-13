package dev.matswuuu.beeswarm.element;

import dev.matswuuu.beeswarm.util.TimeFormatter;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.world.ElementWorldChangeEvent;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyRespawnText extends WorldRotatableElement {

    String mobId;
    String world;
    long respawnTime;

    Text text;

    public EnemyRespawnText(String mobId, String world, long respawnTime) {
        super();

        this.mobId = mobId;
        this.world = world;
        this.respawnTime = respawnTime;

        setOutline(16.65);
        setColor(Palette.WORLD_GREY);
        setWorldRenderDistance(16);

        text = new Text()
                .setPos(4, 0, -0.02)
                .setOriginAndAlign(Relative.CENTER);
        addChild(text);

        registerEvents();
    }

    @Override
    protected void registerEvents() {
        super.registerEvents();
        registerEvent(PreTickEvent.class, event -> {
            val timeLeft = respawnTime - TimeUtil.millis();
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
        registerEvent(ElementWorldChangeEvent.class, event -> setEnabled(event.getTo().equals(world)));
    }

}
