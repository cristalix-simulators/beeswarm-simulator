package dev.matswuuu.beeswarm.entity.mob.enemy.listener;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMobManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.packet.AsyncGamePlayerReceivePacketEvent;
import dev.matswuuu.sprukkit.library.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.packet.PacketHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntityLiving;
import org.bukkit.entity.EntityType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerRegisterPacketHandlerListener {

    EventMobManager eventMobManager;

    @GenericEventHandler
    public void onAsyncGamePlayerSendPacket(AsyncGamePlayerSendPacketEvent<PacketPlayOutSpawnEntityLiving> event) {
        var user = UserUtil.getUser(event.getPlayer());
        var packet = event.getPacket();
        if (packet.c != -1) return;

        var eventMob = eventMobManager.getMob(packet.b);
        if (eventMob != null) {
            packet.c = eventMob.getEntityTypeId();
            return;
        }

        // set entity type id so the client could recognize it
        var mobs = new ArrayList<>(user.getMobs());
        mobs.addAll(user.getTargetMobs());
        var entityTypeId = mobs.stream()
                .filter(mob -> mob.getUuid().equals(packet.b))
                .map(EnemyMob::getEntityTypeId)
                .findFirst()
                .orElse(null);
        if (entityTypeId == null) event.setCancelled(true);
        else packet.c = entityTypeId;
    }

}
