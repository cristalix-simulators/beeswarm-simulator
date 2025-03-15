package dev.matswuuu.beeswarm.mod.listener.bee.data;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.BeeData;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeDataLoadMessageListener implements MessageListener<BeeData> {

    BeeService beeService;

    @Override
    public Class<BeeData> getObjectType() {
        return BeeData.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.BEE_DATA_LOAD;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<BeeData> object) {
        for (val beeData : object) {
            beeService.addBeeData(beeData);
        }
    }

}
