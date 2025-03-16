package dev.matswuuu.beeswarm.mod.listener.hive.screen;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.element.screen.hive.HiveInfoScreen;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.BeeData;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveInfoScreenOpenMessageListener
        implements MessageListener<AdvancedByteBuf> {

    BeeService beeService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_INFO_SCREEN_OPEN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val bees = beeService.getBees();

        val beeDataMap = new HashMap<ClientBee, BeeData>();
        for (val bee : bees) {
            if (bee == null) continue;

            val beeData = beeService.getBeeData(bee.getName());
            beeDataMap.put(bee, beeData);
        }

        new HiveInfoScreen(bees, beeDataMap).open();
    }

}
