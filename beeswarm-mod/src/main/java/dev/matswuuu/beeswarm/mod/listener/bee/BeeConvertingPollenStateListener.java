package dev.matswuuu.beeswarm.mod.listener.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeHiveHandler;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.service.bee.ClientBeeEntityController;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeConvertingPollenStateListener implements MessageListener<Boolean> {

    BeeService beeService;
    ClientBeeEntityController beeEntityController;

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
        val handler = beeEntityController.getHandler(BeeHiveHandler.class);
        val playerId = Enginex.getPlayer().getUniqueID();
        handler.setConverting(playerId, object);

        for (val bee : beeService.getBees()) {
            if (bee != null) bee.setTarget(null);
        }
    }

}
