package dev.matswuuu.beeswarm.mod.entity.mob.enemy;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.StatName;
import dev.matswuuu.beeswarm.mod.element.entity.enemy.RespawnText;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.player.PlayerService;
import dev.matswuuu.beeswarm.mod.service.stat.StatService;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobManager implements Manager {

    Map<String, RespawnText> respawnTexts = new HashMap<>();
    WorldService worldService;
    PlayerService playerService;
    StatService statService;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            val to = event.getTo();
            for (val respawnText : respawnTexts.values())
                updateMobInfo(to, respawnText);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.MOB_INFO_UPDATE,
                this::updateMobInfo
        );
    }

    @Override
    public void initialize() {
        statService.subscribe(StatName.MOB_RESPAWN_TIME, value -> {
            val perks = playerService.getGamePlayer().getPerks();
            if (perks.contains("fast-mob-respawn-perk")) value += 0.15F;

            for (val respawnText : respawnTexts.values()) {
                respawnText.updateTime(value);
            }
        });
    }

    private void updateMobInfo(String world, RespawnText respawnText) {
        if (world.equals(respawnText.getWorld())) {
            WorldContext.add(respawnText);
        } else {
            WorldContext.remove(respawnText);
        }
    }

    private void updateMobInfo(AdvancedByteBuf data) {
        val mobId = data.readString();
        val worldName = data.readString();
        val respawnTime = data.readLong();
        var timeSpawned = data.readLong();
        val location = data.readV3();

        val respawnText = new RespawnText(mobId, worldName, respawnTime);
        respawnText.setPos(location);
        respawnText.setTimeCreated(timeSpawned);
        val oldText = respawnTexts.put(mobId, respawnText);
        WorldContext.remove(oldText);

        updateMobInfo(worldService.getWorldName(), respawnText);
    }

}
