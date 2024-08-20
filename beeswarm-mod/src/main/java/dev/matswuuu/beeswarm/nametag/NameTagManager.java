package dev.matswuuu.beeswarm.nametag;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.event.render.NameTemplateRender;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.FontRenderer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NameTagManager implements Manager {

    Map<UUID, CarvedRectangle> nameTags = new HashMap<>();
    EntityManager entityManager;

    @Override
    public void initialize() {
        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
        }, 0, 1, TimeUnit.SECONDS);

        Enginex.registerEvent(NameTemplateRender.class, event -> {
            event.setCancelled(true);

            val e = event.getEntity();
            if (!(e instanceof Entity)) return;
            val entity = (Entity) e;

            val uuid = entity.getUniqueID();
            if (!nameTags.containsKey(uuid)) {
                val nameTag = new CarvedRectangle();
                nameTags.put(uuid, nameTag);
            }

            var yOffset = 0;

            if (entity instanceof Entity) {
                AbstractEntity<?, ?> abstractEntity = entityManager.getEntity(((Entity) entity).getUniqueID());
                if (abstractEntity instanceof EnemyMob) yOffset++;
            }

            val renderPlayer = Enginex.getMinecraft().getRenderViewEntity();

            val lines = Enginex.getClientApi().languageManager().getCurrentLocale()
                    .formatMessage(event.getName()).split("\n");
            val isSneaking = event.isSneaking();
            GlStateManager.pushMatrix();
            GlStateManager.translate(event.getX(), event.getY(), event.getZ());
            GlStateManager.glNormal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-renderPlayer.getRotationYaw(), 0.0F, 1.0F, 0.0F);

            val isThirdPerson = Enginex.getGameSettings().getThirdPersonView() == 2;
            if (isThirdPerson) GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);

            GlStateManager.rotate((float) (isThirdPerson ? -1 : 1) * renderPlayer.getRotationPitch(), 1.0F, 0.0F, 0.0F);
            GlStateManager.scale(-0.025F, -0.025F, 0.025F);
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.disableTexture2D();

            val fontRenderer = Enginex.getClientApi().fontRenderer();

            var width = 0;
            for (val line : lines)
                width = Math.max(fontRenderer.getStringWidth(line), width);
            width /= 2;

            val height = (lines.length - 1) * 10;
            GlStateManager.color(0.0F, 0.0F, 0.0F, 0.25F);
            val var10000 = -width - 4;
            val var10001 = -3 - height;
            val var10002 = width + 4;
            val x = var10000 + (var10002 - var10000) / 2.0;
            val y = var10001 + (10.0 - var10001) / 2.0;

            val tessellator = Enginex.getClientApi().tessellator();
            val bufferBuilder = tessellator.getBufferBuilder();
            bufferBuilder.begin(5, DefaultVertexFormats.POSITION);
            bufferBuilder.pos(var10000 + 2.0, 10.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10000 + 2.0, 8.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10000, 8.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10000, var10001 + 2.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10000 + 2.0, var10001 + 2.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10000 + 2.0, var10001, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10002 - 2.0, var10001, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10002 - 2.0, var10001 + 2.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10002, var10001 + 2.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10002, 8.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10002 - 2.0, 8.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10002 - 2.0, 10.0, 0.0).endVertex();
            bufferBuilder.pos(x, y, 0.0).endVertex();
            bufferBuilder.pos(var10000 + 2.0, 10.0, 0.0).endVertex();
            tessellator.draw();
            GlStateManager.enableTexture2D();

            GlStateManager.depthMask(true);
            renderNameText(fontRenderer, lines, isSneaking ? 553648127 : -1);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        });
    }

    private void renderNameText(FontRenderer fontRenderer, String[] lines, int color) {
        var yOffset = lines.length * 10;

        for (val line : lines) {
            yOffset -= 10;
            val textHalfSize = fontRenderer.getStringWidth(line) / 2;
            fontRenderer.drawString(line, (float) (-textHalfSize), (float) (-yOffset), color, false);
        }

    }

}
