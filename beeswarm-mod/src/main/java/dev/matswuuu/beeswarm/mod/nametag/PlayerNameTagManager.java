package dev.matswuuu.beeswarm.mod.nametag;

import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.render.NameTemplateRender;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.FontRenderer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.color.Palette;

import java.util.*;

import static ru.cristalix.enginex.Enginex.registerEvent;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerNameTagManager implements Manager {

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(NameTemplateRender.class, event -> {
            val entity = event.getEntity();
            if (!(entity instanceof EntityPlayer)) return;

            event.setCancelled(true);
            val renderPlayer = Enginex.getMinecraft().getRenderViewEntity();
            val lines = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(event.getName()).split("\n");
            val isSneaking = event.isSneaking();
            GlStateManager.pushMatrix();
            GlStateManager.translate(event.getX(), event.getY(), event.getZ());
            GlStateManager.glNormal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-renderPlayer.getRotationYaw(), 0.0F, 1.0F, 0.0F);

            val isThirdPerson = Enginex.getGameSettings().isPlayerInThirdPersonView();
            if (isThirdPerson)
                GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);

            GlStateManager.rotate((float) (isThirdPerson ? -1 : 1) * renderPlayer.getRotationPitch(), 1.0F, 0.0F, 0.0F);
            GlStateManager.scale(-0.025F, -0.025F, 0.025F);
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);

            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.disableTexture2D();
            val fontRenderer = Enginex.getClientApi().fontRenderer();

            var var13 = 0;
            for (String var17 : lines)
                var13 = Math.max(fontRenderer.getStringWidth(var17), var13);

            val j = var13 / 2;
            val height = (lines.length - 1) * 10;
            Palette.BLACK.alpha(0.25).apply();

            val var10000 = -j - 4;
            val var10001 = -3 - height;
            val var30 = j + 4;
            val var20 = var10000 + (var30 - var10000) / 2.0;
            val var22 = var10001 + (10.0 - var10001) / 2.0;
            val tessellator = Enginex.getTessellator();
            val bufferBuilder = Enginex.getBufferBuilder();
            bufferBuilder.begin(5, DefaultVertexFormats.POSITION);
            bufferBuilder.pos(var10000 + 2.0, 10.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var10000 + 2.0, 8.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var10000, 8.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var10000, var10001 + 2.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var10000 + 2.0, var10001 + 2.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var10000 + 2.0, var10001, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var30 - 2.0, var10001, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var30 - 2.0, var10001 + 2.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var30, var10001 + 2.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var30, 8.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var30 - 2.0, 8.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var30 - 2.0, 10.0, 0.0).endVertex();
            bufferBuilder.pos(var20, var22, 0.0).endVertex();
            bufferBuilder.pos(var10000 + 2.0, 10.0, 0.0).endVertex();
            tessellator.draw();
            GlStateManager.enableTexture2D();

            GlStateManager.depthMask(true);
            renderNameText(fontRenderer, lines, isSneaking ? 553648127 : -1);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1F, 1F, 1F, 1F);
            GlStateManager.popMatrix();
        });
    }

    private static void renderNameText(FontRenderer fontRenderer, String[] lines, int color) {
        var yOffset = lines.length * 10;

        for (String line : lines) {
            yOffset -= 10;
            val textHalfSize = fontRenderer.getStringWidth(line) / 2;
            fontRenderer.drawString(line, (float) (-textHalfSize), (float) (-yOffset), color, false);
        }
    }

}
