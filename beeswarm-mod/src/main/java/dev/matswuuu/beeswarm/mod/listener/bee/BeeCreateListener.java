package dev.matswuuu.beeswarm.mod.listener.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeCreateListener implements MessageListener<ClientBee> {

    BeeService beeService;

    @Override
    public Class<ClientBee> getObjectType() {
        return ClientBee.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_BEE_CREATE;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, ClientBee object) {
        beeService.createBee(object);
    }

}
