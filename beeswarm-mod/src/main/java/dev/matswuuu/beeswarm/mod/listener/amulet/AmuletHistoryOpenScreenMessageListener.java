package dev.matswuuu.beeswarm.mod.listener.amulet;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.amulet.element.history.AmuletRestorationScreen;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;

import java.util.ArrayList;
import java.util.Collection;

@Component
public class AmuletHistoryOpenScreenMessageListener implements MessageListener<Amulet> {

    @Override
    public Class<Amulet> getObjectType() {
        return Amulet.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.AMULET_HISTORY_SCREEN_OPEN;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<Amulet> object) {
        new AmuletRestorationScreen(new ArrayList<>(object)).open();
    }

}
