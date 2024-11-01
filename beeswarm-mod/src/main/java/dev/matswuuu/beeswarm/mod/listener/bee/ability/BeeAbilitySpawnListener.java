package dev.matswuuu.beeswarm.mod.listener.bee.ability;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ability.Ability;
import dev.matswuuu.beeswarm.mod.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeAbilitySpawnListener implements MessageListener<Ability> {

    @AutowiredBean
    BeeManager beeManager;

    @Override
    public Class<Ability> getObjectType() {
        return Ability.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_BEE_TOKEN_SPAWN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, Ability object) {
        val bee = beeManager.getBee(object.getBeeIndex());
        val previousToken = beeManager.getTokens().put(bee, object);

        if (previousToken != null) {
            val entity = previousToken.getEntity();
            if (entity != null) Enginex.getWorld().removeEntity(entity);
        }
    }

}
