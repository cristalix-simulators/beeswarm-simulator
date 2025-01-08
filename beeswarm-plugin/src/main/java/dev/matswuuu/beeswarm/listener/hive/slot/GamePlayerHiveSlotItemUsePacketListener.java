package dev.matswuuu.beeswarm.listener.hive.slot;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.packet.hive.slot.item.GamePlayerHiveSlotItemUsePaket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerHiveSlotItemUsePacketListener implements MessageListener<GamePlayerHiveSlotItemUsePaket> {

    GuideService guideService;

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_SLOT_ITEM_USE;
    }

    @Override
    public void onPacketReceived(GamePlayerHiveSlotItemUsePaket packet) {
        User user = packet.getGamePlayer();
        var item = user.getItems().get(packet.getItemName());
        if (item == null) return;

        var amount = Math.min(item.getAmount(), packet.getAmount());

        if (user.getGuideState().getCurrentNpc() == 1)
            guideService.start(user, 2);
        new UserUseSlotItemEvent<>(
                user,
                item,
                -amount,
                packet.getBeeIndex(),
                packet.getByteBuf()
        ).callEvent();
    }

}
