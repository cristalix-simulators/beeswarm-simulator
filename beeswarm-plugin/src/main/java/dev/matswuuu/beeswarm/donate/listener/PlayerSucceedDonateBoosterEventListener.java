package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterPackItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.core.donate.event.PlayerSucceedDonateEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerSucceedDonateBoosterEventListener
        implements BukkitEventListener<PlayerSucceedDonateEvent> {

    ItemService itemService;
    BeeSwarmGamePlayerService playerService;

    @Override
    public void onEvent(PlayerSucceedDonateEvent event) {
        var itemProperties = event.getItemProperties();
        if (itemProperties.getCategory() != TransactionCategory.BOOSTER) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var itemKey = event.getItemKey();
        var item = itemService.deserializeItem(itemKey);
        var amount = event.getAmount();

        if (item instanceof DonateBoosterPackItem packItem) {
            for (var boosterName : packItem.getBoosters()) {
                playerService.addItem(gamePlayer, boosterName, amount);
            }
        } else {
            playerService.addItem(gamePlayer, itemKey, amount);
        }
    }

}
