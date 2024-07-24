package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobManager implements Manager {
    
    EntityManager entityManager;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:spawn_event_mob",
                EventMob.class, mob -> new EntitySpawnEvent(mob).call());
        modTransferManager.registerChannel("bss:remove_event_mob", UUID.class, this::removeEventMob);
        modTransferManager.registerChannel("bss:event_set_target", this::setTargetLocation);
        modTransferManager.registerChannel("bss:event_health", this::updateEventMobHealth);
    }

    public void removeEventMob(UUID uuid) {
        EventMob mob = entityManager.getEntity(uuid);
        if (mob != null) new EntityDieEvent(mob).call();
    }

    private void setTargetLocation(AdvancedByteBuf data) {
        val uuid = data.readUUID();
        val mob = (EventMob) entityManager.getEntity(uuid);
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();

        if (mob != null) mob.setTarget(new V3(x, y, z));
    }

    private void updateEventMobHealth(AdvancedByteBuf data) {
        val uuid = data.readUUID();
        val mob = (EventMob) entityManager.getEntity(uuid);
        if (mob != null) mob.setHealth(data.readInt());
    }
    
}
