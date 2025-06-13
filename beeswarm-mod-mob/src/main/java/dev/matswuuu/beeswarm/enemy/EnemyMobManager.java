package dev.matswuuu.beeswarm.enemy;

import dev.matswuuu.beeswarm.MessageChannel;

import dev.matswuuu.beeswarm.element.EnemyRespawnText;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.world.WorldService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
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

    Map<String, EnemyRespawnText> respawnTexts = new HashMap<>();
    WorldService worldService;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.MOB_INFO_UPDATE,
                this::updateMobInfo
        );
    }

    private void updateMobInfo(AdvancedByteBuf data) {
        val count = data.readInt();
        for (var i = 0; i < count; i++) {
            val mobId = data.readString();
            val worldName = data.readString();
            val respawnTime = TimeUtil.millis() + data.readLong();
            val pos = data.readV3();

            val respawnText = new EnemyRespawnText(mobId, worldName, respawnTime);
            respawnText.setPos(pos.add(0, 2, 0))
                    .setEnabled(worldService.getWorldName().equals(worldName));
            WorldContext.add(respawnText);

            val oldText = respawnTexts.put(mobId, respawnText);
            WorldContext.remove(oldText);
        }
    }

}
