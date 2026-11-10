package dev.matswuuu.simulator.beeswarm.text;

import dev.matswuuu.simulator.util.VisualUtils;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;

/**
 * A text shown in the world once: it faces the camera, floats up and keeps the same on-screen size at
 * any distance ({@link VisualUtils#registerDistanceScale}), then fades out and removes itself. Unlike
 * a visual object it has no id, nothing tracks it and the server cannot update or remove it.
 */
public class ScalingText extends Text {

    /**
     * How long the text is fully visible, in seconds.
     */
    private static final double SHOW_SECONDS = 0.8;
    /**
     * How long the text takes to fade out after {@link #SHOW_SECONDS}, in seconds.
     */
    private static final double FADE_SECONDS = 0.4;

    private ScalingText(V3 pos, String value) {
        setFont(Font.MINECRAFT_TEN_V2);
        setLineHeight(14);
        setOrigin(new V3(0.5, 0.5, 0.5));
        setValue(value);
        setPos(pos);

        VisualUtils.registerRotation(this);
        VisualUtils.registerDistanceScale(this);
    }

    /**
     * Shows the text at the position until it fades out.
     */
    public static void show(V3 pos, String value) {
        ScalingText text = new ScalingText(pos, value);
        WorldContext.add(text);
        Enginex.getTimerManager().after(SHOW_SECONDS, task -> SimpleAnimation
                .playAlpha(text, 0, FADE_SECONDS, EasingFunc.LINEAR)
                .onComplete(WorldContext::remove));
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
