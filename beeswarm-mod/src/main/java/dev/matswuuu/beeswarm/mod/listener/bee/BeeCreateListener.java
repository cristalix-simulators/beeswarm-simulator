package dev.matswuuu.beeswarm.mod.listener.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.Bee;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeCreateListener implements MessageListener<Bee> {

    @AutowiredBean
    BeeService beeService;

    @Override
    public Class<Bee> getObjectType() {
        return Bee.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_BEE_CREATE;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, Bee object) {
        beeService.createBee(object);
    }

}
