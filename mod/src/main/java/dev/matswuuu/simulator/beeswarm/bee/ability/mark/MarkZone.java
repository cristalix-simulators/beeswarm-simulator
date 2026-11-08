package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import dev.matswuuu.simulator.element.WorldCompoundDisplay;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.VisualObject;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.boundingbox.AxisAlignedBB;
import lombok.Getter;
import org.lwjgl.opengl.GL11;

import java.util.UUID;

/**
 * One mark drawn as a pulsing regular polygon outline on the ground with its model standing in the
 * middle.
 *
 * <p>The outline pulses in brightness around the {@link #setColor(Color) color} it is given.
 */
public class MarkZone extends AbstractElement<MarkZone> implements VisualObject {

    private static final int ANGLES = 8;
    private static final double PULSE_SECONDS = 0.5;
    private static final double PULSE_BRIGHTNESS = 0.3;
    private static final float LINE_WIDTH = 1.5F;
    private static final V3 BOTTOM_CENTER = new V3(0.5, 0, 0.5);

    private WorldBedrockModel model;
    @Getter
    private MarkZoneData data;
    /**
     * The box the mark covers in the world.
     */
    @Getter
    private AxisAlignedBB area;

    private Color currentColor = Palette.WHITE;
    private boolean removed;

    public MarkZone(MarkZoneData data) {
        setOrigin(BOTTOM_CENTER);
        setColor(Palette.WHITE);
        applyData(data);
        animateIn();
    }

    @Override
    public UUID getObjectId() {
        return data.getId();
    }

    public void applyData(MarkZoneData data) {
        this.data = data;
        V3 pos = MessageUtils.from(data.getPos());
        double halfSize = data.getSize() / 2;
        this.area = new AxisAlignedBB(
                pos.getX() - halfSize, pos.getY(), pos.getZ() - halfSize,
                pos.getX() + halfSize, pos.getY() + data.getHeight(), pos.getZ() + halfSize
        );

        setPos(pos);
        setSize(new V3(data.getSize(), data.getHeight(), data.getSize()));
        updateModel();
    }

    private void updateModel() {
        if (model != null) {
            removeChild(model);
            model = null;
        }

        ModelDisplay modelDisplay = data.getModelDisplay();
        if (modelDisplay == null || !modelDisplay.isValid()) return;

        model = WorldCompoundDisplay.createModel(modelDisplay);
        model.setOrigin(BOTTOM_CENTER);
        model.setAlign(BOTTOM_CENTER);
        model.setRotation(MessageUtils.from(data.getRotation()));
        addChild(model);
    }

    /**
     * Stops the pulse, so the animation chain lets go of the mark.
     */
    public void markRemoved() {
        removed = true;
    }

    private void animateOut() {
        if (removed) return;

        Animation.play(this, "pulse", PULSE_SECONDS, EasingFunc.EASE_OUT_QUAD,
                (element, progress) -> applyBrightness(1 + PULSE_BRIGHTNESS * progress)
        ).onComplete(element -> animateIn());
    }

    private void animateIn() {
        if (removed) return;

        Animation.play(this, "pulse", PULSE_SECONDS, EasingFunc.EASE_OUT_QUAD,
                (element, progress) -> applyBrightness(1 + PULSE_BRIGHTNESS - PULSE_BRIGHTNESS * progress)
        ).onComplete(element -> animateOut());
    }

    private void applyBrightness(double brightness) {
        currentColor = new Color(
                color.getR() * brightness,
                color.getG() * brightness,
                color.getB() * brightness
        );
    }

    @Override
    public MarkZone setSize(V3 size) {
        super.setSize(size);
        setRenderSize(size.multiply(16));
        return this;
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        currentColor.apply(getAbsoluteAlpha());

        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.translate(0, -0.05, 0);
        GlStateManager.doPolygonOffset(-3.0F, -3.0F);
        GlStateManager.enablePolygonOffset();
        GL11.glLineWidth(LINE_WIDTH * 16);

        double radiusX = size.getX() / 2;
        double radiusZ = size.getZ() / 2;

        Tessellator tessellator = Enginex.getTessellator();
        BufferBuilder buffer = tessellator.getBufferBuilder();
        buffer.begin(GL11.GL_LINE_LOOP, DefaultVertexFormats.POSITION);
        for (int i = 0; i < ANGLES; i++) {
            double angle = 2 * Math.PI * i / ANGLES;
            double x = Math.cos(angle) * radiusX;
            double z = Math.sin(angle) * radiusZ;
            buffer.pos(x * 16, 0, z * 16).endVertex();
        }
        tessellator.draw();

        Palette.WHITE.apply();
        GL11.glLineWidth(1);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.doPolygonOffset(0, 0);
        GlStateManager.disablePolygonOffset();
    }

}
