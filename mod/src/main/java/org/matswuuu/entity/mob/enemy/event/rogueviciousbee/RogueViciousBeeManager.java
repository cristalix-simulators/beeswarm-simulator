package org.matswuuu.entity.mob.enemy.event.rogueviciousbee;

import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTBase;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.nbt.NBTTagString;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.opengl.GL11;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;


@FieldDefaults(level = AccessLevel.PRIVATE)
public class RogueViciousBeeManager {
    final EntityManager entityManager;

    Spike spike;
    List<V3> area;

    public RogueViciousBeeManager(EntityManager entityManager) {
        this.entityManager = entityManager;

        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            val random = new Random();

            val additionalX = random.nextDouble();
            val additionalZ = random.nextDouble();
            val loc = area.get(random.nextInt(area.size())).add(additionalX, 0, additionalZ);

            val tessellator = Enginex.getClientApi().tessellator();
            val bufferBuilder = tessellator.getBufferBuilder();

            bufferBuilder.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);

            val angles = 5;
            val radius = 3;

            val minecraft = Enginex.getMinecraft();
            val entity = minecraft.getRenderViewEntity();

            val pt = minecraft.getTimer().getRenderPartialTicks();
            val prevX = entity.getPrevX();
            val prevY = entity.getPrevY();
            val prevZ = entity.getPrevZ();

            val spikeX = loc.getX() - (entity.getX() - prevX) * pt - prevX;
            val spikeY = loc.getY() - (entity.getY() - prevY) * pt - prevY;
            val spikeZ = loc.getZ() - (entity.getZ() - prevZ) * pt - prevZ;

            GlStateManager.disableLighting();
            GlStateManager.disableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.shadeModel(GL11.GL_SMOOTH);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GlStateManager.disableCull();
            GlStateManager.depthMask(false);

            for (int index = 0; index < angles * 2 + 2; index++) {
                val radians = Math.toRadians(index * 360.0 / angles / 2 - 1 + 45);
                val x = Math.sin(radians) * radius;
                val y = index % 2 == 1 ? 5 : 0;
                val z = Math.cos(radians) * radius;

                bufferBuilder.pos(spikeX + x, spikeY + y, spikeZ + z)
                        .color(235, 64, 52, 100)
                        .endVertex();
            }

            tessellator.draw();

            GlStateManager.depthMask(true);
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_CONSTANT_COLOR);
            GlStateManager.shadeModel(GL11.GL_FLAT);
            GlStateManager.enableTexture2D();
            GlStateManager.enableAlpha();
        }, 0, 3, TimeUnit.SECONDS);

        ModTransfer.registerChannel("bss:spawn_spike", this::spawnSpike);
        ModTransfer.registerChannel("bss:remove_spike", this::removeSpike);
        ModTransfer.registerChannel("bss:spike_area", this::loadSpikeArea);
    }

    private void spawnSpike(ModTransfer data) {
        val world = data.readString();
        val x = data.readInt() + 0.5;
        val y = data.readInt() + 0.5;
        val z = data.readInt() + 0.5;

        val nbtMap = new HashMap<String, NBTBase>(){{
            put("beeswarm", NBTTagString.of("spike"));
        }};
        val nbt = NBTTagCompound.of(nbtMap);
        val texture = ItemStack.of(Item.of(1), 0, 0);
        texture.setTagCompound(nbt);

        spike = new Spike(world, texture, x, y, z);
        spike.onEntityDies(e -> {
            entityManager.removeEntity(spike);
            new ModTransfer().send("bss:spike_found");
        });

        entityManager.addEntity(spike);
    }

    private void removeSpike(ModTransfer data) {
        spike.remove();
        entityManager.removeEntity(spike);
    }

    private void loadSpikeArea(ModTransfer data) {
        val x1 = data.readInt();
        val z1 = data.readInt();
        val x2 = data.readInt();
        val z2 = data.readInt();
        val y = data.readInt();

        area = Utils.getVolume(new V3(x1, y, z1), new V3(x2, y, z2));
    }
}
