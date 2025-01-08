package dev.matswuuu.beeswarm.listener.bee.ability;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.packet.bee.ability.BeeTokenAvailableCollectionPacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import org.springframework.stereotype.Component;

@Component
public class BeeTokenAvailableCollectionPacketListener implements MessageListener<BeeTokenAvailableCollectionPacket> {

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_BEE_TOKEN_AVAILABLE_FOR_COLLECTION;
    }

    @Override
    public void onPacketReceived(BeeTokenAvailableCollectionPacket packet) {
        User user = packet.getGamePlayer();
        var tokenId = packet.getTokenId();
        var ability = user.getBees().getAbility(tokenId);
        if (ability != null) ability.setCanCollect(true);
    }

}
