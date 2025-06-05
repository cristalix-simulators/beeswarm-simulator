package dev.matswuuu.beeswarm.hive.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.service.BeeService;
import dev.matswuuu.beeswarm.hive.message.BeeFeedRequestMessage;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.item.base.treat.Treat;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BeeFeedRequestMessageListener implements MessageListener<BeeFeedRequestMessage> {

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_SLOT_FEED_BEE_MODAL_REQUEST;
    }

    @Override
    public void onPacketReceived(BeeFeedRequestMessage packet) {
        var gamePlayer = packet.<User>getGamePlayer();
        var beeIndex = packet.getBeeIndex();
        var bee = gamePlayer.getBees().get(beeIndex);
        if (bee == null) {
            log.error("Unexpected value. Probably cheater {}", gamePlayer.getId());
            return;
        }

        var itemName = packet.getItemName();
        var treat = (Treat) gamePlayer.getItems().get(itemName);

        long required;
        if (itemName.equals(ItemName.STAR_TREAT)) required = 1;
        else if (bee.getBeeType().color().getFavoriteTreats().contains(itemName)
                && bee.getBeeType().rarity().isCanBeGiftedByTreat()) required = 8_000L;
        else required = -1;

        var favoriteTreats = bee.getBeeType().color().getFavoriteTreats();
        var isFavorite = favoriteTreats.contains(itemName);
        var bond = isFavorite ? treat.getBond() * 2 : treat.getBond();

        ModTransferManager.get().send(MessageChannel.HIVE_SLOT_FEED_BEE_MODAL_LOAD, gamePlayer,
                beeIndex,
                itemName,
                bond,
                required
        );
    }

}
