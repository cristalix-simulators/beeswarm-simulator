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
import gg.cristalix.enginex.Enginex;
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
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.MOB_INFO_UPDATE,
                this::updateMobInfo
        );
    }

    @Override
    public void initialize() {
        statService.subscribe(StatName.MOB_RESPAWN_TIME, v -> {});

        Enginex.getTimerManager().every(1, self -> {
            for (val respawnText : respawnTexts.values()) {
                update(respawnText);
            }
        });
    }

    private void update(RespawnText respawnText) {
        val gamePlayer = playerService.getGamePlayer();
        val perks = gamePlayer.getPerks();
        var mobRespawnTime = gamePlayer.getStatMap().getOrDefault(StatName.MOB_RESPAWN_TIME, 0F);
        if (perks.contains("fast-mob-respawn-perk")) mobRespawnTime += 0.15F;

        respawnText.updateTime(mobRespawnTime);
    }

    private void updateMobInfo(AdvancedByteBuf data) {
        val count = data.readInt();
        for (var i = 0; i < count; i++) {
            val mobId = data.readString();
            val worldName = data.readString();
            val respawnCooldown = data.readInt();
            var timeSpawned = data.readLong();
            val pos = data.readV3();

            val respawnText = new RespawnText(mobId, worldName, respawnCooldown);
            respawnText.setPos(pos.add(0, 2, 0))
                    .setEnabled(worldService.getWorldName().equals(worldName));
            respawnText.setTimeCreated(timeSpawned);
            update(respawnText);
            WorldContext.add(respawnText);

            val oldText = respawnTexts.put(mobId, respawnText);
            WorldContext.remove(oldText);
        }
    }

}
