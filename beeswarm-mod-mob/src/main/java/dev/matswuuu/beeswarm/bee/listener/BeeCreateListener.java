package dev.matswuuu.beeswarm.bee.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.BeeService;

import dev.matswuuu.beeswarm.bee.ClientBee;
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
        return MessageChannel.HIVE_BEE_CREATE;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, ClientBee object) {
        beeService.createBee(object);
    }

}
