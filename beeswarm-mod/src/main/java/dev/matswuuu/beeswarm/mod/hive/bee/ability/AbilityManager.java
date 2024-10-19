package dev.matswuuu.beeswarm.mod.hive.bee.ability;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.AbilityReader;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.hive.bee.Bee;
import dev.matswuuu.beeswarm.mod.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class AbilityManager implements Manager {

    Map<Bee, Ability> tokens = new HashMap<>();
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
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_BEE_TOKEN_SPAWN,
                Ability.class, this::createToken
        );
    }

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(new AbilityReader());
    }

    private void createToken(Ability ability) {
        val bee = beeManager.getBee(ability.getBeeIndex());
        beeManager.getTokens().put(bee, ability);
        val previousToken = tokens.put(bee, ability);

        if (previousToken != null) {
            val entity = previousToken.getEntity();
            if (entity != null) Enginex.getWorld().removeEntity(entity);
        }
    }

}
