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

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * A text shown in the world once: it faces the camera, floats up and keeps the same on-screen size at
 * any distance ({@link VisualUtils#registerDistanceScale}), then fades out and removes itself. Unlike
 * a visual object it has no id and the server cannot update it, but tagged texts can be removed
 * early with {@link #removeTagged}.
 */
public class ScalingText extends Text {

    /**
     * key = tag. The tagged texts still shown.
     */
    private static final Map<String, Set<ScalingText>> TAGGED = new HashMap<>();

    private final World startWorld = Enginex.getWorld();
    private final String tag;
    private double animationScale;

    private ScalingText(V3 pos, String value, String tag) {
        this.tag = tag;
        setOrigin(new V3(0.5, 0.5, 0.5));
        setValue(value);
        setPos(pos);

        registerEvent(PreTickEvent.class, event -> {
            if (!Objects.equals(startWorld, Enginex.getWorld())) {
                remove();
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
                .onComplete(element -> remove());
    }

    private void remove() {
        WorldContext.remove(this);
        if (tag == null) return;

        Set<ScalingText> texts = TAGGED.get(tag);
        if (texts != null && texts.remove(this) && texts.isEmpty()) {
            TAGGED.remove(tag);
        }
    }

    /**
     * Shows the text at the position until it fades out.
     */
    public static void show(V3 pos, String value) {
        show(pos, value, null);
    }

    /**
     * Shows the text at the position until it fades out or, if tagged, until
     * {@link #removeTagged} removes its tag.
     */
    public static void show(V3 pos, String value, String tag) {
        ScalingText text = new ScalingText(pos, value, tag);
        if (tag != null) {
            TAGGED.computeIfAbsent(tag, key -> new HashSet<>()).add(text);
        }
        text.playAnimation();
        WorldContext.add(text);
    }

    /**
     * Removes every still shown text with the tag at once, without fading it out.
     */
    public static void removeTagged(String tag) {
        Set<ScalingText> texts = TAGGED.remove(tag);
        if (texts == null) return;

        for (ScalingText text : texts) {
            Animation.stop(text);
            WorldContext.remove(text);
        }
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
