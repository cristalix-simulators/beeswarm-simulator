package org.matswuuu;


import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.val;
import org.lwjgl.opengl.GL11;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import org.matswuuu.entity.mob.enemy.antchallenge.AntChallengeManager;
import org.matswuuu.entity.mob.enemy.field.FieldMobManager;
import org.matswuuu.entity.token.TokenManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.BindManager;
import org.matswuuu.hud.ClickManager;
import org.matswuuu.hud.HealthBar;
import org.matswuuu.hud.Statics;
import org.matswuuu.hud.amulet.AmuletConfirmation;
import org.matswuuu.hud.effects.EffectsManager;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.inventory.stats.StatsManager;
import org.matswuuu.particle.field.FieldBoost;
import org.matswuuu.shop.Shop;
import org.matswuuu.structure.StructureManager;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.structure.blender.BlenderCraft;
import org.matswuuu.structure.blender.BlenderStart;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.ModTransfer;

import static org.lwjgl.opengl.GL11.GL_TRIANGLE_FAN;

public class Mod extends JavaMod {
    @Override
    public void onLoad() {
    }

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize();

        new TokenManager();
        val worldsManager = new WorldsManager();
        val beeManager = new BeeManager(worldsManager);
        val entityManager = new EntityManager(worldsManager);
        val enemyMobManager = new EnemyMobManager(entityManager, beeManager);
        new FieldMobManager(entityManager, beeManager, enemyMobManager);
        new AntChallengeManager(entityManager, enemyMobManager, beeManager);
        val statsManager = new StatsManager();
        val inventoryManager = new InventoryManager(statsManager);
        val structureManager = new StructureManager(worldsManager);
        new BindManager(inventoryManager, structureManager);
        new SlotManager(inventoryManager);
        new HealthBar();
        new Statics();
        new EffectsManager();
        new ClickManager();
        new FieldBoost();
        new AmuletConfirmation();


        Enginex.registerEvent(RenderPass.class, event -> {
            val minecraft = Enginex.getMinecraft();
            val entity = minecraft.getRenderViewEntity();

            val pt = minecraft.getTimer().getRenderPartialTicks();
            val prevX = entity.getPrevX();
            val prevY = entity.getPrevY();
            val prevZ = entity.getPrevZ();

            val spikeX = 0 - (entity.getX() - prevX) * pt - prevX;
            val spikeY = 110 - (entity.getY() - prevY) * pt - prevY;
            val spikeZ = 0 - (entity.getZ() - prevZ) * pt - prevZ;

            val x = 0;
            val z = 0;
            val r = 3;
            val y = 3;

            GlStateManager.disableLighting();
            GlStateManager.disableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.shadeModel(GL11.GL_SMOOTH);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GlStateManager.disableCull();
            GlStateManager.depthMask(false);
//
//            val tessellator = Enginex.getClientApi().tessellator();
//            val bufferBuilder = tessellator.getBufferBuilder();
//            bufferBuilder.begin(GL11.GL_POINTS, DefaultVertexFormats.POSITION_COLOR);
//

            GL11.glTranslated(spikeX, spikeY, spikeZ);
            GL11.glBegin(GL_TRIANGLE_FAN);

            GL11.glVertex2f(x, z); // Center
            for(float i = 0.0f; i <= 360; i++)
                GL11.glVertex2f((float) (r * Math.cos(Math.PI * i / 180.0) + x), (float) (r * Math.sin(Math.PI * i / 180.0) + z));

            GL11.glEnd();


            for (double k = 0; k <= 360; k += 0.1) {
                val xx = (float) (x + r * Math.cos(Math.toRadians(k)));
                val zz = (float) (z - r * Math.sin(Math.toRadians(k)));

//                GL11.glTranslated(spikeX, spikeY, spikeZ);
//                GL11.glBegin(GL11.GL_TRIANGLES);
//                GL11.glVertex3d(0, 1 + 0.5D, 0);
//                GL11.glVertex3d(xx, 0, 0);
//                GL11.glVertex3d(0, 0, zz);
//                GL11.glEnd();

////                bufferBuilder.pos(spikeX + xx, spikeY, spikeZ + zz)
////                        .color(235, 64, 52, 1)
////                        .endVertex();

            }
//
//            tessellator.draw();
//
//            GlStateManager.depthMask(true);
//            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_CONSTANT_COLOR);
//            GlStateManager.shadeModel(GL11.GL_FLAT);
//            GlStateManager.enableTexture2D();
//            GlStateManager.enableAlpha();
        });


        ModTransfer.registerChannel("bss:shop_open", Shop::new);
        ModTransfer.registerChannel("bss:blender_start", BlenderStart::new);
        ModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);

        new ModTransfer().send("bss:loaded");
    }
}
