package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class AbilityManager implements Manager {

    BeeManager beeManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val entity = event.getEntity();
            if (!(entity instanceof Ability)) return;
            val ability = (Ability) entity;
            val bee = beeManager.getBee(ability.getBeeIndex());
            beeManager.getTokens().remove(bee);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:spawn_bee_token", Ability.class, this::createToken);
    }

    private void createToken(Ability ability) {
        new EntitySpawnEvent(ability).call();
        val bee = beeManager.getBee(ability.getBeeIndex());
        beeManager.getTokens().put(bee, ability);
    }

}
