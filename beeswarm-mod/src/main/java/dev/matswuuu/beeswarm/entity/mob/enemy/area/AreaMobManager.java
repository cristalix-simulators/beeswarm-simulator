package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;

import java.util.Random;

public class AreaMobManager implements Manager {

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:create-area-mob", EnemyMob.class,
                mob -> new EntitySpawnEvent<>(mob).call());
    }

}
