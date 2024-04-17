package org.matswuuu.entity.mob.enemy.event.rogueviciousbee;

import dev.xdark.clientapi.event.render.RenderPass;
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
import org.matswuuu.hive.bee.BeeEntity;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;


@FieldDefaults(level = AccessLevel.PRIVATE)
public class RogueViciousBeeManager {
    final Set<V3> circlesCache = new HashSet<>();
    final Set<Spike> spikes = new HashSet<>();
    final EntityManager entityManager;

    SmallSpike smallSpike;
    List<V3> area;
    long last;
    int alpha = 1;

    public RogueViciousBeeManager(WorldsManager worldsManager, EntityManager entityManager) {
        this.entityManager = entityManager;

        val random = new Random();
        val radius = 0.7;

        Enginex.registerEvent(RenderPass.class, event -> {
            if (last == 0) return;

            val world = smallSpike.getWorld();
            if (!world.equals(worldsManager.getWorldName())) return;

            alpha = alpha >= 100 ? 1 : (int) ((System.currentTimeMillis() - last) / 30);

            val minecraft = Enginex.getMinecraft();
            val entity = minecraft.getRenderViewEntity();

            val pt = minecraft.getTimer().getRenderPartialTicks();
            val prevX = entity.getPrevX();
            val prevY = entity.getPrevY();
            val prevZ = entity.getPrevZ();

            GlStateManager.disableLighting();
            GlStateManager.disableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.shadeModel(GL11.GL_SMOOTH);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_CONSTANT_COLOR);
            GlStateManager.disableCull();
            GlStateManager.depthMask(false);

            for (val loc : circlesCache) {
                val spikeX = loc.getX() - (entity.getX() - prevX) * pt - prevX;
                val spikeY = loc.getY() - (entity.getY() - prevY) * pt - prevY;
                val spikeZ = loc.getZ() - (entity.getZ() - prevZ) * pt - prevZ;

                val tessellator = Enginex.getClientApi().tessellator();
                val bufferBuilder = tessellator.getBufferBuilder();

                bufferBuilder.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
                for (int i = 0; i <= 360; i++) {
                    val x = radius * Math.cos(Math.PI * i / 180);
                    val z = radius * Math.sin(Math.PI * i / 180);

                    bufferBuilder.pos(spikeX + x, spikeY, spikeZ + z)
                            .color(255, 0, 0, alpha)
                            .endVertex();
                }

                tessellator.draw();
            }

            GlStateManager.depthMask(true);
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_CONSTANT_COLOR);
            GlStateManager.shadeModel(GL11.GL_FLAT);
            GlStateManager.enableTexture2D();
            GlStateManager.enableAlpha();
        });

        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            if (area == null) return;

            val world = smallSpike.getWorld();
            if (!world.equals(worldsManager.getWorldName())) return;

            val nbtMap = new HashMap<String, NBTBase>(){{
                put("beeswarm", NBTTagString.of("spike"));
            }};
            val nbt = NBTTagCompound.of(nbtMap);
            val texture = ItemStack.of(Item.of(1), 0, 0);
            texture.setTagCompound(nbt);

            clearSpikes();

            for (val loc : circlesCache) {
                val spike = new Spike(world, texture, loc.getX(), loc.getY(), loc.getZ());

                spikes.add(spike);
                entityManager.addEntity(spike);
            }

            circlesCache.clear();
            Collections.shuffle(area);
            last = System.currentTimeMillis();

            for (int i = 0; i < 20; i++) {
                val loc = area.get(i);

                val x = loc.getX() + random.nextDouble();
                val y = loc.getY();
                val z = loc.getZ() + random.nextDouble();

                circlesCache.add(new V3(x, y, z));
            }
        }, 0, 3, TimeUnit.SECONDS);

        ModTransfer.registerChannel("bss:spawn_spike", this::spawnSpike);
        ModTransfer.registerChannel("bss:remove_spike", data -> removeSpike());
        ModTransfer.registerChannel("bss:load_spike_area", this::loadSpikeArea);
        ModTransfer.registerChannel("bss:vicious_left", this::left);
    }

    private void spawnSpike(ModTransfer data) {
        val world = data.readString();
        val x = data.readInt() + 0.5;
        val y = data.readInt() + 0.5;
        val z = data.readInt() + 0.5;

        val nbtMap = new HashMap<String, NBTBase>(){{
            put("beeswarm", NBTTagString.of("small_spike"));
        }};
        val nbt = NBTTagCompound.of(nbtMap);
        val texture = ItemStack.of(Item.of(1), 0, 0);
        texture.setTagCompound(nbt);

        smallSpike = new SmallSpike(world, texture, x, y, z);
        smallSpike.onCollisionStateChanges((e, state) -> {
            removeSpike();
            new ModTransfer().send("bss:spike_found");
        });

        entityManager.addEntity(smallSpike);
    }

    private void removeSpike() {
        entityManager.removeEntity(smallSpike);
    }

    private void loadSpikeArea(ModTransfer data) {
        val x1 = data.readInt();
        val z1 = data.readInt();
        val x2 = data.readInt();
        val z2 = data.readInt();
        val y = data.readInt() + 1.05;

        area = Utils.getVolume(new V3(x1, y, z1), new V3(x2, y, z2));
    }

    private void clearSpikes() {
        for (val spike : spikes)
            entityManager.removeEntity(spike);

        spikes.clear();
    }

    private void left(ModTransfer data) {
        clearSpikes();

        last = 0;
        area = null;
    }
}
