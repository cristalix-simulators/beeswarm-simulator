package dev.matswuuu.beeswarm.entity.mob.enemy.listener;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMobManager;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.Entity;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntityLiving;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerSpawnEntityLivingPacketEventListener {

    EventMobManager eventMobManager;

    @GenericEventHandler
    public void onAsyncGamePlayerSendPacket(AsyncGamePlayerSendPacketEvent<PacketPlayOutSpawnEntityLiving> event) {
        var user = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var packet = event.getPacket();
        if (packet.c != -1) return;

        var nbtWatcher = packet.watcherItems.stream()
                .filter(v -> v.a().equals(Entity.CUSTOM_NBT))
                .findFirst()
                .orElse(null);

        if (nbtWatcher != null) {
            var nbt = (NBTTagCompound) nbtWatcher.b();
            if (nbt.hasUUID(NBTKey.OWNER_ID)) {
                var ownerId = nbt.getUUID(NBTKey.OWNER_ID);
                if (!ownerId.equals(user.getId())) {
                    event.setCancelled(true);
                    return;
                }
            }

            if (nbt.hasKey(NBTKey.ENTITY_ID)) {
                packet.c = nbt.getInt(NBTKey.ENTITY_ID);
                return;
            }
        }

        // set entity type id so the client could recognize it
        var mobs = new ArrayList<>(user.getMobs());
        mobs.addAll(user.getTargetMobs());
        mobs.stream()
                .filter(mob -> mob.getUuid().equals(packet.b))
                .map(EnemyMob::getEntityTypeId)
                .findFirst()
                .ifPresentOrElse(
                        entityTypeId -> packet.c = entityTypeId,
                        () -> event.setCancelled(true)
                );
    }

}
