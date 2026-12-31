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
 * <p>Everything is drawn as flat, hard-edged square pixels, the way Minecraft's own particles look: the
 * orb is a small camera-facing pixel-art sprite with a white core, the trail is a row of square
 * particles that shrink a pixel at a time as they age, and every bee it hits gets a ring of pixels
 * rasterized on the ground plane and a sparkle whose arms shrink away. Fades go in steps rather than
 * smoothly: sprites lose their outer layers of pixels, and alpha moves in quarters. Red pulses glow
 * red, blue pulses blue.
 */
public class PulseRenderer implements Bean {

    /**
     * The size of one pixel, in blocks.
     */
    private static final double PIXEL = 0.1;
    /**
     * How many steps alpha fades in.
     */
    private static final int ALPHA_STEPS = 4;
    /**
     * The orb sprite. Digits are layers, {@code 1} the white core, higher ones further out; {@code .}
     * is empty.
     */
    private static final int[][] ORB = parseSprite(
            "..4444..",
            ".433334.",
            "43222234",
            "43211234",
            "43211234",
            "43222234",
            ".433334.",
            "..4444.."
    );
    private static final int ORB_LAYERS = 4;
    /**
     * The sparkle at a hit bee, in the same format as {@link #ORB}.
     */
    private static final int[][] SPARKLE = parseSprite(
            "....3....",
            "....3....",
            "....2....",
            "...212...",
            "332111233",
            "...212...",
            "....2....",
            "....3....",
            "....3...."
    );
    private static final int SPARKLE_LAYERS = 3;
    private static final double SPARKLE_PIXEL = PIXEL * 1.5;
    /**
     * How much of the way to white each layer is, by layer.
     */
    private static final double[] LAYER_WHITENESS = {0.75, 0.35, 0, 0};
    /**
     * How opaque each layer is, by layer.
     */
    private static final double[] LAYER_ALPHA = {1, 0.9, 0.75, 0.45};
    /**
     * Trail particle sizes in pixels, from newest to oldest.
     */
    private static final int[] TRAIL_SIZES = {3, 2, 1};
    private static final double FLASH_START_RADIUS = 0.15;
    private static final double FLASH_END_RADIUS = 1.3;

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
     * The camera's right and up directions this frame, which the sprites are drawn across.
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
        // Faint outer layers would be cut off by the alpha test.
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GlStateManager.depthMask(false);
        GlStateManager.shadeModel(GL11.GL_FLAT);

        Tessellator tessellator = Enginex.getTessellator();
        BufferBuilder buffer = tessellator.getBufferBuilder();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (Pulse pulse : pulses) {
            drawTrail(buffer, pulse, now);
            drawFlashes(buffer, pulse, now);
            drawOrb(buffer, pulse);
        }
        tessellator.draw();

        Palette.WHITE.apply();
        GlStateManager.depthMask(true);
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    /**
     * Works out two directions across the camera's view from where the viewer looks, so a sprite drawn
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

    /**
     * The orb loses its outer layers of pixels as it fades, so it shrinks in steps at the last bee.
     */
    private void drawOrb(BufferBuilder buffer, Pulse pulse) {
        double brightness = pulse.getBrightness();
        if (brightness <= 0) return;

        int layers = (int) Math.ceil(brightness * ORB_LAYERS);
        double[] head = pulse.getHead();
        drawSprite(buffer, pulse, ORB, layers, PIXEL, head[0], head[1], head[2], 1);
    }

    /**
     * Square particles that drop a pixel of size and step towards the bee's color as they age.
     */
    private void drawTrail(BufferBuilder buffer, Pulse pulse, long now) {
        for (Pulse.TrailPoint point : pulse.getTrail()) {
            double age = Math.min(1, (now - point.getTime()) / (double) Pulse.TRAIL_MILLIS);
            int step = Math.min(TRAIL_SIZES.length - 1, (int) (age * TRAIL_SIZES.length));
            double whiteness = LAYER_WHITENESS[Math.min(step + 1, LAYER_WHITENESS.length - 1)];
            double alpha = stepAlpha(0.85 * (1 - age));
            if (alpha <= 0) continue;

            double size = TRAIL_SIZES[step] * PIXEL;
            billboardQuad(buffer, point.getX(), point.getY(), point.getZ(), -size / 2, -size / 2, size,
                    whiten(pulse.getRed(), whiteness), whiten(pulse.getGreen(), whiteness),
                    whiten(pulse.getBlue(), whiteness), alpha);
        }
    }

    /**
     * A ring of pixels rasterized flat around the hit bee, plus a sparkle at the bee that dies out
     * faster.
     */
    private void drawFlashes(BufferBuilder buffer, Pulse pulse, long now) {
        for (Pulse.Flash flash : pulse.getFlashes()) {
            double progress = Math.min(1, (now - flash.getTime()) / (double) Pulse.FLASH_MILLIS);
            double eased = 1 - (1 - progress) * (1 - progress);
            double radius = FLASH_START_RADIUS + (FLASH_END_RADIUS - FLASH_START_RADIUS) * eased;
            double alpha = stepAlpha(1 - progress);
            if (alpha > 0) {
                drawRing(buffer, pulse, flash, radius, alpha);
            }

            double burst = 1 - Math.min(1, progress * 2);
            if (burst > 0) {
                int layers = (int) Math.ceil(burst * SPARKLE_LAYERS);
                drawSprite(buffer, pulse, SPARKLE, layers, SPARKLE_PIXEL,
                        flash.getX(), flash.getY(), flash.getZ(), 0.8);
            }
        }
    }

    /**
     * Fills the grid cells a circle of the radius passes through, a bright cell thick, with a fainter
     * cell of the bee's color just outside it.
     */
    private void drawRing(BufferBuilder buffer, Pulse pulse, Pulse.Flash flash, double radius, double alpha) {
        double radiusCells = radius / PIXEL;
        int extent = (int) Math.ceil(radiusCells) + 2;
        double whiteness = LAYER_WHITENESS[0];
        float coreRed = whiten(pulse.getRed(), whiteness);
        float coreGreen = whiten(pulse.getGreen(), whiteness);
        float coreBlue = whiten(pulse.getBlue(), whiteness);
        double outerAlpha = stepAlpha(alpha * 0.5);

        for (int cellX = -extent; cellX <= extent; cellX++) {
            for (int cellZ = -extent; cellZ <= extent; cellZ++) {
                double offset = Math.sqrt(cellX * cellX + cellZ * cellZ) - radiusCells;
                if (Math.abs(offset) <= 0.5) {
                    groundQuad(buffer, flash, cellX, cellZ, coreRed, coreGreen, coreBlue, alpha);
                } else if (offset > 0.5 && offset <= 1.5 && outerAlpha > 0) {
                    groundQuad(buffer, flash, cellX, cellZ,
                            pulse.getRed(), pulse.getGreen(), pulse.getBlue(), outerAlpha);
                }
            }
        }
    }

    private static void groundQuad(BufferBuilder buffer, Pulse.Flash flash, int cellX, int cellZ,
                                   float red, float green, float blue, double alpha) {
        double minX = flash.getX() + (cellX - 0.5) * PIXEL;
        double minZ = flash.getZ() + (cellZ - 0.5) * PIXEL;
        double y = flash.getY();
        color(buffer.pos(minX, y, minZ), red, green, blue, alpha).endVertex();
        color(buffer.pos(minX, y, minZ + PIXEL), red, green, blue, alpha).endVertex();
        color(buffer.pos(minX + PIXEL, y, minZ + PIXEL), red, green, blue, alpha).endVertex();
        color(buffer.pos(minX + PIXEL, y, minZ), red, green, blue, alpha).endVertex();
    }

    /**
     * Draws a camera-facing sprite centred on the point, only the layers up to {@code layers}.
     */
    private void drawSprite(BufferBuilder buffer, Pulse pulse, int[][] sprite, int layers, double pixel,
                            double x, double y, double z, double alpha) {
        int rows = sprite.length;
        for (int row = 0; row < rows; row++) {
            int[] cells = sprite[row];
            for (int column = 0; column < cells.length; column++) {
                int layer = cells[column];
                if (layer == 0 || layer > layers) continue;

                double whiteness = LAYER_WHITENESS[layer - 1];
                double u = (column - cells.length / 2.0) * pixel;
                double v = (rows / 2.0 - row - 1) * pixel;
                billboardQuad(buffer, x, y, z, u, v, pixel,
                        whiten(pulse.getRed(), whiteness), whiten(pulse.getGreen(), whiteness),
                        whiten(pulse.getBlue(), whiteness), LAYER_ALPHA[layer - 1] * alpha);
            }
        }
    }

    /**
     * A camera-facing square whose bottom left corner is {@code u} right and {@code v} up of the point.
     */
    private void billboardQuad(BufferBuilder buffer, double x, double y, double z, double u, double v,
                               double size, float red, float green, float blue, double alpha) {
        vertex(buffer, x, y, z, u, v, red, green, blue, alpha);
        vertex(buffer, x, y, z, u + size, v, red, green, blue, alpha);
        vertex(buffer, x, y, z, u + size, v + size, red, green, blue, alpha);
        vertex(buffer, x, y, z, u, v + size, red, green, blue, alpha);
    }

    private void vertex(BufferBuilder buffer, double x, double y, double z, double u, double v,
                        float red, float green, float blue, double alpha) {
        color(buffer.pos(
                x + right[0] * u + up[0] * v,
                y + right[1] * u + up[1] * v,
                z + right[2] * u + up[2] * v
        ), red, green, blue, alpha).endVertex();
    }

    private static float whiten(float channel, double whiteness) {
        return (float) (channel + (1 - channel) * whiteness);
    }

    /**
     * Rounds alpha up to the next of {@link #ALPHA_STEPS} steps, so fades flicker down in steps.
     */
    private static double stepAlpha(double alpha) {
        if (alpha <= 0) return 0;
        return Math.ceil(alpha * ALPHA_STEPS) / ALPHA_STEPS;
    }

    private static int[][] parseSprite(String... rows) {
        int[][] sprite = new int[rows.length][];
        for (int row = 0; row < rows.length; row++) {
            String line = rows[row];
            sprite[row] = new int[line.length()];
            for (int column = 0; column < line.length(); column++) {
                char cell = line.charAt(column);
                sprite[row][column] = cell == '.' ? 0 : cell - '0';
            }
        }
        return sprite;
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
