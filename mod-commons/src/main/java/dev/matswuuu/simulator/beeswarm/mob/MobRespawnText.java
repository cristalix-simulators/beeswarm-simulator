package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.util.TimeUtils;
import dev.matswuuu.simulator.util.VisualUtils;
import dev.matswuuu.simulator.visual.VisualObject;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.util.TimeUtil;
import lombok.Getter;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Shows the name and level of a killed mob and counts down the time left until it can respawn, and
 * hides itself once it is up.
 */
public class MobRespawnText extends VerticalLayout implements VisualObject {

    private final Text text;

    @Getter
    private MobRespawnTextData data;
    /**
     * {@link TimeUtil#monotonicMillis()} the mob can respawn at.
     */
    private long respawnAt;

    public MobRespawnText(MobRespawnTextData data) {
        setInset(14);
        setSpacing(14);
        setOutline(16.65);
        setScale(0.16);
        setColor(Palette.WORLD_GRAY);
        setOrigin(0.5, 0.5, 0.5);
        setWorldRenderDistance(16);

        this.text = new Text()
                .setPos(new V3(4, 0, -0.02))
                .setOriginAndAlign(Relative.CENTER);
        addChild(text);

        VisualUtils.registerRotation(this);
        registerEvent(PreTickEvent.class, event -> updateText());
        applyData(data);
    }

    @Override
    public UUID getObjectId() {
        return data.getId();
    }

    public void applyData(MobRespawnTextData data) {
        this.data = data;
        this.respawnAt = TimeUtil.monotonicMillis() + data.getMillisLeft();
        setPos(MessageUtils.from(data.getPos()));
        setEnabled(true);
        updateText();
    }

    private void updateText() {
        long millisLeft = respawnAt - TimeUtil.monotonicMillis();
        if (millisLeft <= 0) {
            setEnabled(false);
            return;
        }

        text.setValue(String.format("%s §7Ур. %d\n\uE0C4 %s",
                data.getDisplayName(),
                data.getLevel(),
                TimeUtils.formatDuration(TimeUnit.MILLISECONDS, millisLeft)));

        V3 textSize = text.getSize();
        setSize(new V3(textSize.getX() + 8, textSize.getY() + 8, 0).multiply(getScale()));
        setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
    }

}
