package org.matswuuu.utils;

import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.game.Minecraft;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.math.BlockPos;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.opengl.RenderHelper;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import dev.xdark.clientapi.renderer.entity.RenderManager;
import lombok.val;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.Point;
import org.lwjgl.util.Rectangle;
import org.lwjgl.util.glu.PartialDisk;
import org.lwjgl.util.glu.Sphere;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.Color;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

public class Element extends AbstractElement {

    private final Sphere sphere = new Sphere();

    public Element() {
        this.sphere.setDrawStyle(100012);
        this.sphere.setNormals(1000023);
        this.setOrigin(new V3(4, 4, 4));
        setPos(new V3(0, 110, 0));
    }

    public final void render(double partialTicks, double mouseX, double mouseY) {
        this.applyColor();

        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);


        SimpleDrawer.drawLine(
                new V3(0, 100, 0),
                new V3(0, 120, 0),
                12,
                Palette.GREEN_DARK.getColor()
        );

        SimpleDrawer.drawCarvedRect(10, 10, 10, 10, 5, true, new boolean[]{true}, Palette.GREEN_DARK.getColor());




        GlStateManager.depthMask(true);
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_CONSTANT_COLOR);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
    }
}
