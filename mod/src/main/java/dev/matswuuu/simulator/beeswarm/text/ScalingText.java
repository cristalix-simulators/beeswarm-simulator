package dev.matswuuu.simulator.beeswarm.text;

import dev.matswuuu.simulator.util.VisualUtils;
import dev.xdark.clientapi.render.font.Font;
import dev.xdark.clientapi.world.World;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import org.lwjgl.opengl.GL11;

import java.util.Objects;

/**
 * A text shown in the world once: it faces the camera, floats up and keeps the same on-screen size at
 * any distance ({@link VisualUtils#registerDistanceScale}), then fades out and removes itself. Unlike
 * a visual object it has no id, nothing tracks it and the server cannot update or remove it.
 */
public class ScalingText extends Text {

    private final World startWorld = Enginex.getWorld();
    private double animationScale;

    private ScalingText(V3 pos, String value) {
        setOrigin(new V3(0.5, 0.5, 0.5));
        setValue(value);
        setPos(pos);

        registerEvent(PreTickEvent.class, event -> {
            if (!Objects.equals(startWorld, Enginex.getWorld())) {
                WorldContext.remove(this);
            }
        });
        registerEvent(PreRenderEvent.class, event -> GL11.glDepthFunc(GL11.GL_ALWAYS));
        registerEvent(PostRenderEvent.class, event -> GL11.glDepthFunc(GL11.GL_LEQUAL));

        VisualUtils.registerRotation(this);
        VisualUtils.registerDistanceScale(this, distance -> distance * 0.05 * animationScale);
    }

    private void playAnimation() {
        Animation.play(this, "scale", 0.3, (element, progress) -> animationScale = progress)
                .playAfter(1, (element, progress) -> {})
                .playAfter(0.3, (element, progress) -> animationScale = 1 - progress)
                .onComplete(WorldContext::remove);
    }

    /**
     * Shows the text at the position until it fades out.
     */
    public static void show(V3 pos, String value) {
        ScalingText text = new ScalingText(pos, value);
        text.playAnimation();
        WorldContext.add(text);
    }

    @Override
    public Text setSize(V3 size) {
        setRenderSize(VisualUtils.worldSize(size, getRotation()));
        return super.setSize(size);
    }

    @Override
    public Text setRotation(V3 rotation) {
        setRenderSize(VisualUtils.worldSize(getSize(), rotation));
        return super.setRotation(rotation);
    }

}
