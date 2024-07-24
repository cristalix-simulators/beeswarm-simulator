package dev.matswuuu.beeswarm.entity.mob.enemy.area.field;

import dev.matswuuu.beeswarm.event.entity.EntityCollisionChangeEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.Random;

public class FieldMobManager implements Manager {

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityCollisionChangeEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof FieldMob)
                ((FieldMob) entity).setRandomLocation(new V3(getRandomValue(), 0, getRandomValue()));
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:create_field_mob", FieldMob.class,
                mob -> new EntitySpawnEvent(mob).call());
    }

    private double getRandomValue() {
        val random = new Random();
        val number = random.nextDouble();
        return random.nextBoolean() ? number : -number;
    }

}
