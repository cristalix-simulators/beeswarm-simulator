package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.data.entity.bee.BeeData;
import dev.matswuuu.beeswarm.hive.slot.payload.BeeFeedModalLoadPayload;
import dev.matswuuu.beeswarm.hive.slot.payload.BeeFeedModalRequestLoadPayload;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.data.item.treat.Treat;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeFeedRequestLoadPayloadListener implements PayloadListener<BeeFeedModalRequestLoadPayload> {

    MessageService messageService;
    BeeService beeService;

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_SLOT_FEED_BEE_MODAL_REQUEST;
    }

    @Override
    public void onMessage(Player player, BeeFeedModalRequestLoadPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var beeIndex = payload.getBeeIndex();
        var bee = gamePlayer.getBees().get(beeIndex);
        if (bee == null) {
            log.error("Unexpected value. Probably cheater {}", gamePlayer.getId());
            return;
        }

        var itemName = payload.getItemName();
        var treat = gamePlayer.<Treat>getItem(itemName);
        if (treat == null) {
            log.error("Unexpected value. Probably cheater {}", gamePlayer.getId());
            return;
        }

        long required;
        if (itemName.equals(ItemName.STAR_TREAT)) {
            required = 1;
        } else if (bee.getBeeType().getColor().getFavoriteTreats().contains(itemName)
                && beeService.canBeGiftedWithTreat(bee.getBeeType().getRarity())) {
            required = beeService.getTreatGiftAmount();
        } else {
            required = -1;
        }

        var bond = beeService.getFeedXp(gamePlayer, bee, treat);

        var beeData = BeeData.builder()
                .name(bee.getBeeType().getName())
                .level(bee.getLevel())
                .bond(bee.getBond())
                .gifted(bee.isGifted())
                .build();
        var sendPayload = BeeFeedModalLoadPayload.builder()
                .beeIndex(beeIndex)
                .beeData(beeData)
                .vip(gamePlayer.isVip())
                .itemName(itemName)
                .totalItem(treat.getAmount())
                .treatBond(bond)
                .giftedRequired(required)
                .build();
        messageService.send(player, MessageChannel.HIVE_SLOT_FEED_BEE_MODAL_LOAD, sendPayload);
    }

}
