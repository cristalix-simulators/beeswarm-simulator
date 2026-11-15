package dev.matswuuu.simulator.beeswarm.equipment.sprinkler;

import dev.matswuuu.simulator.element.WorldCompoundDisplay;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.VisualObject;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.particle.ParticleManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import dev.xdark.clientapi.util.ParticleType;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;
import org.lwjgl.opengl.GL11;

import java.time.Duration;
import java.util.Random;
import java.util.UUID;

/**
 * One placed sprinkler drawn as a regular polygon outline of its area on the ground with its model
 * standing in the middle. Every {@link SprinklerData#getUsageInterval() usageInterval}, water
 * particles splash over the area.
 */
public class SprinklerVisual extends AbstractElement<SprinklerVisual> implements VisualObject {

    private static final int ANGLES = 32;
    /**
     * The height of the box the sprinkler is culled by, in blocks.
     */
    private static final double HEIGHT = 1;
    /**
     * In blocks.
     */
    private static final double OUTLINE_WIDTH = 0.15;
    /**
     * How far the outline floats above the ground, in blocks, so it does not z-fight with it.
     */
    private static final double OUTLINE_LIFT = 0.02;
    private static final double PIXELS_PER_BLOCK = 16;
    private static final V3 BOTTOM_CENTER = new V3(0.5, 0, 0.5);
    private static final Color OUTLINE_COLOR = new Color(0.35, 0.7, 1.0);

    private static final double PARTICLES_PER_SQUARE_BLOCK = 0.6;
    private static final int MAX_PARTICLES = 96;
    /**
     * How high above the ground particles appear, in blocks.
     */
    private static final double PARTICLE_LIFT = 0.2;

    private final Random random = new Random();

    private WorldBedrockModel model;
    @Getter
    private SprinklerData data;
    /**
     * The middle of the bottom of the sprinkler in the world, in blocks.
     */
    private V3 worldPos;
    /**
     * The epoch millis particles splash next at, or {@code 0} if they never do.
     */
    private long nextSplashTime;

    public SprinklerVisual(SprinklerData data) {
        setOrigin(BOTTOM_CENTER);
        setColor(OUTLINE_COLOR);
        applyData(data);
    }

    @Override
    public UUID getObjectId() {
        return data.getId();
    }

    public void applyData(SprinklerData data) {
        this.data = data;
        this.worldPos = MessageUtils.from(data.getPos());
        double diameter = data.getRadius() * 2;

        setPos(worldPos);
        setSize(new V3(diameter, HEIGHT, diameter));
        updateModel();
        scheduleSplash(System.currentTimeMillis());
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

    private void scheduleSplash(long now) {
        Duration usageInterval = data.getUsageInterval();
        if (usageInterval == null || usageInterval.isZero() || usageInterval.isNegative()) {
            nextSplashTime = 0;
            return;
        }
        nextSplashTime = now + usageInterval.toMillis();
    }

    /**
     * Splashes particles over the area if its time came.
     */
    public void tick(long now) {
        if (nextSplashTime == 0 || now < nextSplashTime) return;

        scheduleSplash(now);
        splash();
    }

    private void splash() {
        ParticleManager particleManager = Enginex.getMinecraft().getParticleManager();
        double radius = data.getRadius();
        int count = (int) Math.min(MAX_PARTICLES, Math.ceil(PARTICLES_PER_SQUARE_BLOCK * Math.PI * radius * radius));
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * 2 * Math.PI;
            // The square root spreads the points evenly over the area instead of crowding the middle
            double distance = radius * Math.sqrt(random.nextDouble());
            particleManager.spawnEffectParticle(
                    ParticleType.WATER_SPLASH,
                    worldPos.getX() + Math.cos(angle) * distance,
                    worldPos.getY() + PARTICLE_LIFT,
                    worldPos.getZ() + Math.sin(angle) * distance,
                    0, 0, 0
            );
        }
    }

    /**
     * @param size in blocks; stored in the world context's pixels, so the origin, the model's align
     *             and the culling box all use the same units
     */
    @Override
    public SprinklerVisual setSize(V3 size) {
        V3 pixelSize = size.multiply(PIXELS_PER_BLOCK);
        super.setSize(pixelSize);
        setRenderSize(pixelSize);
        return this;
    }

    /**
     * Draws the outline as a flat ring with a width in blocks: GL lines are measured in screen
     * pixels, get notched corners when wide and are capped by many drivers.
     */
    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        color.apply(getAbsoluteAlpha());

        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.doPolygonOffset(-3.0F, -3.0F);
        GlStateManager.enablePolygonOffset();

        double centerX = size.getX() / 2;
        double centerZ = size.getZ() / 2;
        double halfWidth = OUTLINE_WIDTH * PIXELS_PER_BLOCK / 2;
        // The world context flips Y, so up is negative here
        double y = -OUTLINE_LIFT * PIXELS_PER_BLOCK;

        Tessellator tessellator = Enginex.getTessellator();
        BufferBuilder buffer = tessellator.getBufferBuilder();
        buffer.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION);
        for (int i = 0; i <= ANGLES; i++) {
            double angle = 2 * Math.PI * i / ANGLES;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            buffer.pos(centerX + cos * (centerX + halfWidth), y, centerZ + sin * (centerZ + halfWidth)).endVertex();
            buffer.pos(centerX + cos * (centerX - halfWidth), y, centerZ + sin * (centerZ - halfWidth)).endVertex();
        }
        tessellator.draw();

        Palette.WHITE.apply();
        GlStateManager.doPolygonOffset(0, 0);
        GlStateManager.disablePolygonOffset();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
    }

}
