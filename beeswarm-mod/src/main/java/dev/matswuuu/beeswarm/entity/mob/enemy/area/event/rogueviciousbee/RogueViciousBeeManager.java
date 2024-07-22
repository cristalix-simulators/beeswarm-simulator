package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.event.entity.EntityCollisionChangeEvent;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.structure.WorldManager;
import dev.matswuuu.sprukkit.event.EventManager;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.module.Manager;
import dev.matswuuu.sprukkit.util.ItemBuilder;
import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.opengl.GL11;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.structure.WorldsManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;


@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class RogueViciousBeeManager implements Manager {
    
    final Set<V3> circlesCache = new HashSet<>();
    final WorldManager worldManager;
    final EntityManager entityManager;

    ScheduledFuture<?> future;
    String world;
    SpikeArea area;
    long last;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityCollisionChangeEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Spike) ModTransferManager.get().send("bss:spike_damage");
        });
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            if (!event.getTo().equals(world)) clearSpikes();
        });
        Enginex.registerEvent(RenderPass.class, event -> {
            val passed = System.currentTimeMillis() - last;
            if (passed >= 3_000) last = System.currentTimeMillis();
            val radius = passed / 3_000;

            if (!worldManager.getWorldName().equals(world) || (last == 0)) return;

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

            for (val v3 : circlesCache) {
                val spikeX = v3.getX() - (entity.getX() - prevX) * pt - prevX;
                val spikeY = v3.getY() - (entity.getY() - prevY) * pt - prevY;
                val spikeZ = v3.getZ() - (entity.getZ() - prevZ) * pt - prevZ;

                val tessellator = Enginex.getClientApi().tessellator();
                val bufferBuilder = tessellator.getBufferBuilder();

                bufferBuilder.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
                for (int i = 0; i <= 360; i++) {
                    val x = radius * Math.cos(Math.PI * i / 180);
                    val z = radius * Math.sin(Math.PI * i / 180);
                    bufferBuilder.pos(spikeX + x, spikeY, spikeZ + z)
                            .color(255, 0, 0, 100)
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
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:load_spike_area", this::loadSpikeArea);
        modTransferManager.registerChannel("bss:vicious_left", data -> left());
    }

    private void loadSpikeArea(AdvancedByteBuf data) {
        world = data.readString();
        val x1 = data.readDouble();
        val z1 = data.readDouble();
        val x2 = data.readDouble();
        val z2 = data.readDouble();
        val y = data.readDouble() + 0.05;
        area = new SpikeArea(new V3(x1, y, z1), new V3(x2, y, z2));
        future = Enginex.getClientApi().syncExecutorService()
                .scheduleAtFixedRate(this::shuffleArea, 0, 3, TimeUnit.SECONDS);
    }

    private void shuffleArea() {
        if (!worldManager.getWorldName().equals(world)) return;

        clearSpikes();
        for (val v3 : circlesCache)
            new EntitySpawnEvent(new Spike(new Location(world, v3))).call();

        circlesCache.addAll(area.getRandomPoints());
    }

    private void clearSpikes() {
        circlesCache.clear();
        for (val entity : entityManager.getEntities(Spike.class))
            new EntityDieEvent(entity).call();
    }

    private void left() {
        clearSpikes();
        last = 0;
        area = null;
        future.cancel(false);
    }
    
}
