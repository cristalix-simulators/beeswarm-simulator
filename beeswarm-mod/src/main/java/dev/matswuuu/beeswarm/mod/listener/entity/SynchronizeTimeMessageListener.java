package dev.matswuuu.beeswarm.mod.listener.entity;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.entity.EntityManager;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SynchronizeTimeMessageListener implements MessageListener<Long> {

    @AutowiredBean
    EntityManager entityManager;

    @Override
    public Class<Long> getObjectType() {
        return long.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.ENTITY_SYNCHRONIZE_TIME;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, Long object) {
        entityManager.getLoop().setLast(object);
    }

}
