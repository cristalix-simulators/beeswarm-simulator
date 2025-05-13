package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.core.donate.PlayerSucceedDonateEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerSucceedDonateItemEventListener
        implements BukkitEventListener<PlayerSucceedDonateEvent> {

    ItemService itemService;
    BeeSwarmGamePlayerService playerService;

    @Override
    public void onEvent(PlayerSucceedDonateEvent event) {
        var itemProperties = event.getItemProperties();
        if (itemProperties.getCategory() != TransactionCategory.GAME_ITEM) return;

        var itemKey = event.getItemKey();
        if (itemService.itemExists(itemKey)) {
            var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
            playerService.addItem(gamePlayer, itemKey, event.getAmount());
        }
    }

}
