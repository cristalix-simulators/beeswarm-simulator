package dev.matswuuu.beeswarm.entity.mob.enemy.listener;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMobManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.packet.PacketHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntityLiving;
import org.bukkit.entity.EntityType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerRegisterPacketHandlerListener {

    PacketHandler packetHandler;
    EventMobManager eventMobManager;

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var player = event.getPlayer();
        packetHandler.onPacketOut(PacketPlayOutSpawnEntityLiving.class, player, (_, packet) -> {
            if (packet.c != -1) return;

            // set entity type id so the client could recognize it
            packet.c = user.getMobs().stream()
                    .filter(mob -> mob.getUuid().equals(packet.b))
                    .map(EnemyMob::getEntityTypeId)
                    .findFirst()
                    .orElseGet(() -> {
                        var mob = eventMobManager.getMob(packet.b);
                        return mob == null ? EntityType.ARMOR_STAND.typeId : mob.getEntityTypeId();
                    });
        });
    }

}
