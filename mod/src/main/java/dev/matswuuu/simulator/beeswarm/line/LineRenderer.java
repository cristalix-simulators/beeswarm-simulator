package dev.matswuuu.simulator.beeswarm.line;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.game.Minecraft;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Draws the lines the server sends ({@link LinesPayload}) straight in the world with raw GL, each one
 * until it expires. Ported from the legacy client's {@code LineDrawer}.
 */
public class LineRenderer implements Bean {

    /**
     * Lines received but not drawn yet: payloads may arrive off the render thread.
     */
    private final Queue<Line> pending = new ConcurrentLinkedQueue<>();
    /**
     * Render thread only.
     */
    private final List<Line> lines = new ArrayList<>();

    @Override
    public void init() {
        MessageService.registerListener(LinesPayload.class, LinesPayload.CHANNEL, this::onLines);
        Enginex.registerEvent(RenderPass.class, event -> render());
    }

    @Override
    public void destroy() {
        pending.clear();
        lines.clear();
    }

    private void onLines(LinesPayload payload) {
        if (payload.getLines() == null) return;

        for (LineData data : payload.getLines()) {
            if (data == null || data.getFrom() == null || data.getTo() == null) continue;

            pending.add(new Line(
                    MessageUtils.from(data.getFrom()),
                    MessageUtils.from(data.getTo()),
                    data.getWidth(),
                    toColor(data.getColor()),
                    data.getDurationMillis()
            ));
        }
    }

    /**
     * Not {@code new Color(int)}, which reads the top byte as alpha and would make {@code 0xRRGGBB}
     * transparent.
     */
    private static Color toColor(int rgb) {
        return new Color(
                ((rgb >> 16) & 0xFF) / 255.0,
                ((rgb >> 8) & 0xFF) / 255.0,
                (rgb & 0xFF) / 255.0
        );
    }

    private void render() {
        Line next;
        while ((next = pending.poll()) != null) {
            lines.add(next);
        }
        if (lines.isEmpty()) return;

        Minecraft minecraft = Enginex.getMinecraft();
        Entity viewer = minecraft.getRenderViewEntity();
        if (viewer == null) return;

        float partialTicks = minecraft.getTimer().getRenderPartialTicks();
        double prevX = viewer.getPrevX();
        double prevY = viewer.getPrevY();
        double prevZ = viewer.getPrevZ();
        double x = prevX + (viewer.getX() - prevX) * partialTicks;
        double y = prevY + (viewer.getY() - prevY) * partialTicks;
        double z = prevZ + (viewer.getZ() - prevZ) * partialTicks;

        GlStateManager.pushMatrix();
        GlStateManager.translate(-x, -y, -z);
        GlStateManager.disableTexture2D();

        Tessellator tessellator = Enginex.getTessellator();
        BufferBuilder buffer = tessellator.getBufferBuilder();
        long now = System.currentTimeMillis();
        Iterator<Line> iterator = lines.iterator();
        while (iterator.hasNext()) {
            Line line = iterator.next();
            line.getColor().apply();
            GlStateManager.glLineWidth(line.getWidth());
            buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
            buffer.pos(line.getFrom().getX(), line.getFrom().getY(), line.getFrom().getZ()).endVertex();
            buffer.pos(line.getTo().getX(), line.getTo().getY(), line.getTo().getZ()).endVertex();
            tessellator.draw();

            if (line.isExpired(now)) {
                iterator.remove();
            }
        }

        Palette.WHITE.apply();
        GlStateManager.glLineWidth(1);
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

}
