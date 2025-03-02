package dev.matswuuu.beeswarm.mod.element.notice;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MutableV3;
import ru.cristalix.enginex.util.math.V3;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
@SuppressWarnings("unchecked")
public abstract class InfoNotice<T extends InfoNotice<T>> extends VerticalLayout {

    String worldName;
    Text textElement;
    V3 mid;
    double radius = 1.25;
    Runnable runnable;

    boolean playerHover;

    public InfoNotice() {
        this.textElement = new Text()
                .setAutoSkip(240)
                .setPosZ(-0.05);

        setInset(14);
        setScale(0.16);
        setColor(Palette.WORLD_GREY);
        setOutline(16.65);
        setOrigin(Relative.LEFT);
        setEnabled(false);
        addChild(textElement);

        registerEvents();
    }

    abstract public double getDistance(double nearestDistance);

    private void registerEvents() {
        registerEvent(PreRenderEvent.class, event -> {
            val playerV3 = Enginex.getGameSettings().getInterpolatedPlayerPos();
            val midX = mid.getX();
            val midY = mid.getY();
            val midZ = mid.getZ();

            var theta = Math.atan2(midX - playerV3.getX(), midZ - playerV3.getZ());
            val x = midX + radius * -Math.cos(theta);
            val z = midZ + radius * Math.sin(theta);
            setPos(new V3(x, midY, z));
        });
        registerEvent(PreTransformEvent.class, event -> {
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            val rotation = new MutableV3(
                    -renderViewEntity.getPrevRotationPitch(),
                    renderViewEntity.getPrevRotationYaw()
            );

            val distance = Enginex.getGameSettings().getInterpolatedPlayerPos().clone()
                    .add(0, Enginex.getPlayer().getEyeHeight(), 0).distance(pos);
            val scale = Math.max(0.1, distance * 0.05) +
                    (Enginex.getGameSettings().getThirdPersonView() == 1 ? 0.08 : 0);
            setScale(scale);

            setRotation(new V3(rotation));
        });
    }

    public T setText(String text) {
        textElement.setValue(text);
        rescale();
        setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
        return (T) this;
    }

    public T setMid(V3 mid) {
        this.mid = mid;
        setPos(mid);
        return (T) this;
    }

    public void setPlayerHover(boolean state) {
        if (playerHover == state) return;
        this.playerHover = state;

        if (state) {
            setEnabled(true);
            Animation.play(this, "disable", 0.15, AbstractElement::setAlpha);
        } else {
            Animation.play(this, "disable", 0.15, (e, progress) -> setAlpha(1 - progress))
                    .onComplete(e -> setEnabled(false));
        }
    }

}
