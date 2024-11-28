package dev.matswuuu.beeswarm.mod.listener.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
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
public class BeeConvertingPollenStateListener implements MessageListener<Boolean> {

    @AutowiredBean
    BeeService beeService;
    @AutowiredBean
    HiveSlotService hiveSlotService;

    @Override
    public Class<Boolean> getObjectType() {
        return Boolean.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_CONVERT;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, Boolean object) {
        hiveSlotService.setConverting(object);
        for (val bee : beeService.getBees())
            if (bee != null) bee.setGatheringBlock(null);
    }

}
