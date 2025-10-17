package dev.matswuuu.beeswarm.bee.ability.listener.activate.triangulate;

import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.opengl.GL11;


@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Triangulate extends AbstractElement<Triangulate> {

    V3 pos1 = new V3();
    Entity entity;

    public Triangulate() {
        setFrustumCulling(false);
    }

    public Triangulate setPos1(V3 pos1) {
        this.pos1 = pos1;
        setPos(new V3(0, pos1.getY(), 0));
        return this;
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        val pos2 = EntityUtil.getEntityV3(entity);
        val pos3 = Enginex.getGameSettings().getInterpolatedPlayerPos().clone();

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.scale(16, 16, 16);
        applyColor();

        val tessellator = Enginex.getTessellator();
        val bufferBuilder = tessellator.getBufferBuilder();

        bufferBuilder.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(-pos1.getX(), 0, pos1.getZ()).endVertex();
        bufferBuilder.pos(-pos2.getX(), 0, pos2.getZ()).endVertex();
        bufferBuilder.pos(-pos3.getX(), 0, pos3.getZ()).endVertex();
        tessellator.draw();

        Palette.ORANGE_LIGHT.apply();
        GlStateManager.glLineWidth(4);
        bufferBuilder.begin(GL11.GL_LINE_LOOP, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(-pos1.getX(), 0, pos1.getZ()).endVertex();
        bufferBuilder.pos(-pos2.getX(), 0, pos2.getZ()).endVertex();
        bufferBuilder.pos(-pos3.getX(), 0, pos3.getZ()).endVertex();
        tessellator.draw();

        Palette.WHITE.apply();
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

}