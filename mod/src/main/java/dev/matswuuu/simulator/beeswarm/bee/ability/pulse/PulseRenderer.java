package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import dev.matswuuu.simulator.beeswarm.bee.BeeColor;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.game.Minecraft;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Draws the pulses the server fires ({@link PulsePayload}) hopping between the player's own bees, with
 * raw GL in {@link RenderPass}, like {@code LineRenderer}.
 *
 * <p>A pulse is an additive glow: a soft halo around a bright core that always faces the camera, a
 * fading trail behind it and a ring flash spreading on the ground plane at every bee it hits. Red
 * pulses glow red, blue pulses blue.
 */
public class PulseRenderer implements Bean {

    private static final int DISC_SEGMENTS = 16;
    private static final double HALO_RADIUS = 0.45;
    private static final double CORE_RADIUS = 0.14;
    /**
     * How much of the way to white the core is.
     */
    private static final double CORE_WHITENESS = 0.65;
    private static final float TRAIL_GLOW_WIDTH = 9;
    private static final float TRAIL_CORE_WIDTH = 3;
    private static final double FLASH_START_RADIUS = 0.15;
    private static final double FLASH_END_RADIUS = 1.3;
    /**
     * In blocks.
     */
    private static final double FLASH_WIDTH = 0.12;
    private static final double BURST_RADIUS = 0.8;

    private final BeeSwarmService beeSwarmService;
    /**
     * Pulses received but not drawn yet: payloads may arrive off the render thread.
     */
    private final Queue<Pulse> pending = new ConcurrentLinkedQueue<>();
    /**
     * Render thread only.
     */
    private final List<Pulse> pulses = new ArrayList<>();
    /**
     * The camera's right and up directions this frame, which the glow discs are drawn across.
     */
    private final double[] right = new double[3];
    private final double[] up = new double[3];

    public PulseRenderer(BeeSwarmService beeSwarmService) {
        this.beeSwarmService = beeSwarmService;
    }

    @Override
    public void init() {
        MessageService.registerListener(PulsePayload.class, PulsePayload.CHANNEL, this::onPulse);
        Enginex.registerEvent(RenderPass.class, event -> render());
    }

    @Override
    public void destroy() {
        pending.clear();
        pulses.clear();
    }

    private void onPulse(PulsePayload payload) {
        double[] from = payload.getFrom();
        List<Integer> slotIds = payload.getSlotIds();
        if (from == null || from.length < 3 || slotIds == null || slotIds.isEmpty()) return;

        int[] route = new int[slotIds.size()];
        for (int index = 0; index < route.length; index++) {
            Integer slotId = slotIds.get(index);
            route[index] = slotId == null ? -1 : slotId;
        }

        float[] color = getColor(payload.getBeeColor());
        pending.add(new Pulse(color[0], color[1], color[2], from, route, payload.getHopMillis(),
                System.currentTimeMillis()));
    }

    private static float[] getColor(BeeColor beeColor) {
        if (beeColor == BeeColor.RED) return new float[]{1.0F, 0.22F, 0.18F};
        if (beeColor == BeeColor.BLUE) return new float[]{0.22F, 0.55F, 1.0F};
        return new float[]{1.0F, 0.9F, 0.6F};
    }

    private void render() {
        Pulse next;
        while ((next = pending.poll()) != null) {
            pulses.add(next);
        }
        if (pulses.isEmpty()) return;

        Minecraft minecraft = Enginex.getMinecraft();
        Entity viewer = minecraft.getRenderViewEntity();
        if (viewer == null) return;

        long now = System.currentTimeMillis();
        Iterator<Pulse> iterator = pulses.iterator();
        while (iterator.hasNext()) {
            Pulse pulse = iterator.next();
            pulse.update(beeSwarmService, now);
            if (pulse.isFinished()) {
                iterator.remove();
            }
        }
        if (pulses.isEmpty()) return;

        float partialTicks = minecraft.getTimer().getRenderPartialTicks();
        double x = viewer.getPrevX() + (viewer.getX() - viewer.getPrevX()) * partialTicks;
        double y = viewer.getPrevY() + (viewer.getY() - viewer.getPrevY()) * partialTicks;
        double z = viewer.getPrevZ() + (viewer.getZ() - viewer.getPrevZ()) * partialTicks;
        updateCameraAxes(viewer, partialTicks);

        GlStateManager.pushMatrix();
        GlStateManager.translate(-x, -y, -z);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        // The glow fades to a zero alpha, which the alpha test would cut off in a hard edge.
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GlStateManager.depthMask(false);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        Tessellator tessellator = Enginex.getTessellator();
        BufferBuilder buffer = tessellator.getBufferBuilder();
        for (Pulse pulse : pulses) {
            drawTrail(tessellator, buffer, pulse, now);
            drawFlashes(tessellator, buffer, pulse, now);
            drawOrb(tessellator, buffer, pulse);
        }

        Palette.WHITE.apply();
        GlStateManager.glLineWidth(1);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.depthMask(true);
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    /**
     * Works out two directions across the camera's view from where the viewer looks, so a disc drawn
     * across them faces the camera. Third person views look along the same line, so they work too.
     */
    private void updateCameraAxes(Entity viewer, float partialTicks) {
        double yaw = Math.toRadians(viewer.getPrevRotationYaw()
                + (viewer.getRotationYaw() - viewer.getPrevRotationYaw()) * partialTicks);
        double pitch = Math.toRadians(viewer.getPrevRotationPitch()
                + (viewer.getRotationPitch() - viewer.getPrevRotationPitch()) * partialTicks);

        double lookX = -Math.sin(yaw) * Math.cos(pitch);
        double lookY = -Math.sin(pitch);
        double lookZ = Math.cos(yaw) * Math.cos(pitch);

        right[0] = Math.cos(yaw);
        right[1] = 0;
        right[2] = Math.sin(yaw);

        // up = right × look, both unit length and perpendicular, so it is unit length too
        up[0] = right[1] * lookZ - right[2] * lookY;
        up[1] = right[2] * lookX - right[0] * lookZ;
        up[2] = right[0] * lookY - right[1] * lookX;
    }

    private void drawOrb(Tessellator tessellator, BufferBuilder buffer, Pulse pulse) {
        double brightness = pulse.getBrightness();
        if (brightness <= 0) return;

        double[] head = pulse.getHead();
        // Shrinks as it fades, so it does not just turn see-through at the last bee.
        double scale = 0.4 + 0.6 * brightness;
        drawDisc(tessellator, buffer, head[0], head[1], head[2], HALO_RADIUS * scale,
                pulse.getRed(), pulse.getGreen(), pulse.getBlue(), 0.55 * brightness);
        drawDisc(tessellator, buffer, head[0], head[1], head[2], CORE_RADIUS * scale,
                whiten(pulse.getRed()), whiten(pulse.getGreen()), whiten(pulse.getBlue()), brightness);
    }

    private static float whiten(float channel) {
        return (float) (channel + (1 - channel) * CORE_WHITENESS);
    }

    /**
     * A camera-facing disc, fully opaque in the middle and see-through at the rim.
     */
    private void drawDisc(Tessellator tessellator, BufferBuilder buffer, double x, double y, double z,
                          double radius, float red, float green, float blue, double alpha) {
        buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        color(buffer.pos(x, y, z), red, green, blue, alpha).endVertex();
        for (int segment = 0; segment <= DISC_SEGMENTS; segment++) {
            double angle = 2 * Math.PI * segment / DISC_SEGMENTS;
            double cos = Math.cos(angle) * radius;
            double sin = Math.sin(angle) * radius;
            color(buffer.pos(
                    x + right[0] * cos + up[0] * sin,
                    y + right[1] * cos + up[1] * sin,
                    z + right[2] * cos + up[2] * sin
            ), red, green, blue, 0).endVertex();
        }
        tessellator.draw();
    }

    /**
     * A wide faint line under a thin bright one, both fading towards the trail's old end.
     */
    private void drawTrail(Tessellator tessellator, BufferBuilder buffer, Pulse pulse, long now) {
        if (pulse.getTrail().size() < 2) return;

        drawTrailLine(tessellator, buffer, pulse, now, TRAIL_GLOW_WIDTH, 0.35,
                pulse.getRed(), pulse.getGreen(), pulse.getBlue());
        drawTrailLine(tessellator, buffer, pulse, now, TRAIL_CORE_WIDTH, 0.9,
                whiten(pulse.getRed()), whiten(pulse.getGreen()), whiten(pulse.getBlue()));
    }

    private void drawTrailLine(Tessellator tessellator, BufferBuilder buffer, Pulse pulse, long now,
                               float width, double alpha, float red, float green, float blue) {
        GlStateManager.glLineWidth(width);
        buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        for (Pulse.TrailPoint point : pulse.getTrail()) {
            double age = Math.min(1, (now - point.getTime()) / (double) Pulse.TRAIL_MILLIS);
            color(buffer.pos(point.getX(), point.getY(), point.getZ()), red, green, blue, alpha * (1 - age))
                    .endVertex();
        }
        tessellator.draw();
    }

    /**
     * A ring spreading flat around the hit bee, plus a burst of glow at the bee that dies out faster.
     */
    private void drawFlashes(Tessellator tessellator, BufferBuilder buffer, Pulse pulse, long now) {
        for (Pulse.Flash flash : pulse.getFlashes()) {
            double progress = Math.min(1, (now - flash.getTime()) / (double) Pulse.FLASH_MILLIS);
            double eased = 1 - (1 - progress) * (1 - progress);
            double radius = FLASH_START_RADIUS + (FLASH_END_RADIUS - FLASH_START_RADIUS) * eased;
            double alpha = 1 - progress;

            buffer.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);
            for (int segment = 0; segment <= DISC_SEGMENTS * 2; segment++) {
                double angle = Math.PI * segment / DISC_SEGMENTS;
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                color(buffer.pos(flash.getX() + cos * (radius + FLASH_WIDTH), flash.getY(),
                                flash.getZ() + sin * (radius + FLASH_WIDTH)),
                        pulse.getRed(), pulse.getGreen(), pulse.getBlue(), 0).endVertex();
                color(buffer.pos(flash.getX() + cos * radius, flash.getY(), flash.getZ() + sin * radius),
                        whiten(pulse.getRed()), whiten(pulse.getGreen()), whiten(pulse.getBlue()), alpha)
                        .endVertex();
            }
            tessellator.draw();

            double burst = 1 - Math.min(1, progress * 2);
            if (burst > 0) {
                drawDisc(tessellator, buffer, flash.getX(), flash.getY(), flash.getZ(),
                        BURST_RADIUS * (0.5 + 0.5 * eased), pulse.getRed(), pulse.getGreen(), pulse.getBlue(),
                        0.6 * burst);
            }
        }
    }

    private static BufferBuilder color(BufferBuilder buffer, float red, float green, float blue, double alpha) {
        return buffer.color(
                (int) (red * 255),
                (int) (green * 255),
                (int) (blue * 255),
                (int) (Math.max(0, Math.min(1, alpha)) * 255)
        );
    }

}
