package dev.matswuuu.beeswarm.listener.hive.slot;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.packet.hive.slot.item.GamePlayerHiveSlotItemUseMessage;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerHiveSlotItemUseMessageListener implements MessageListener<GamePlayerHiveSlotItemUseMessage> {

    GuideService guideService;

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_SLOT_ITEM_USE;
    }

    @Override
    public void onPacketReceived(GamePlayerHiveSlotItemUseMessage message) {
        User gamePlayer = message.getGamePlayer();
        var itemName = message.getItemName();
        var item = gamePlayer.getItems().get(itemName);
        if (item == null) return;

        var amount = message.getAmount();
        if (item.getAmount() < amount) {
            log.warn("Player {} doesn't have {}:{}. Probably cheater", gamePlayer.getId(), itemName, amount);
            return;
        }

        if (gamePlayer.getGuideState().getCurrentNpc() == 1)
            guideService.start(gamePlayer, 2);

        new UserUseSlotItemEvent<>(
                gamePlayer,
                item,
                -amount,
                message.getBeeIndex(),
                message.getByteBuf()
        ).callEvent();
    }

}
