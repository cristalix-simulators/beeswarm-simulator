package dev.matswuuu.beeswarm.mod.entity.mob.enemy;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mod.element.entity.enemy.MissText;
import dev.matswuuu.beeswarm.mod.element.entity.enemy.RespawnText;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldPostContext;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobManager implements Manager {

    Map<String, RespawnText> respawnTexts = new HashMap<>();
    @AutowiredBean
    WorldService worldService;
    @AutowiredBean
    BeeService beeService;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof EnemyMob)
                beeService.getTargetMobs().remove(mob);
        });
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            val to = event.getTo();
            for (val respawnText : respawnTexts.values())
                updateRespawnText(to, respawnText);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.MOB_MISS,
                int.class, this::miss
        );
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.MOB_RESPAWN_TEXTS_LOAD,
                RespawnText.class, this::loadRespawnTexts
        );
        modTransferManager.registerChannel(
                ModTransferChannel.MOB_RESPAWN_TEXT_UPDATE,
                this::updateRespawnText
        );
    }

    private void miss(int entityId) {
        val entity = Enginex.getWorld().getEntity(entityId);
        if (entity == null) return;

        val bb = entity.getEntityBoundingBox();
        val entityHeight = bb.getMaxY() - bb.getMinY();
        val x = entity.getX() + Math.random() * 0.6 - 0.3;
        val y = entity.getY() + entityHeight * 0.7 + entityHeight * 0.3 * Math.random();
        val z = entity.getZ() + Math.random() * 0.6 - 0.3;

        WorldPostContext.add(new MissText(x, y, z));
    }

    private void updateRespawnText(String world, RespawnText respawnText) {
        if (world.equals(respawnText.getWorld())) WorldContext.add(respawnText);
        else WorldContext.remove(respawnText);
    }

    private void loadRespawnTexts(Collection<RespawnText> respawnTexts) {
        for (val respawnText : respawnTexts) {
            this.respawnTexts.put(respawnText.getMobId(), respawnText);
            updateRespawnText(worldService.getWorldName(), respawnText);
        }
    }

    private void updateRespawnText(AdvancedByteBuf data) {
        val respawnText = respawnTexts.get(data.readString());
        respawnText.setTimeCreated(data.readLong());
        respawnText.setRespawnCooldown(data.readInt());
        WorldContext.add(respawnText);
    }

}