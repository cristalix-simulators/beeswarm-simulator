package dev.matswuuu.beeswarm.donate.listener;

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
public class PlayerSucceedDonateBeeEventListener
        implements BukkitEventListener<PlayerSucceedDonateEvent> {

    BeeSwarmGamePlayerService playerService;

    @Override
    public void onEvent(PlayerSucceedDonateEvent event) {
        var itemProperties = event.getItemProperties();
        if (itemProperties.getCategory() != TransactionCategory.PET) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var eggName = event.getItemKey();

        var purchasedDonateItems = gamePlayer.getPurchasedDonateItems();
        if (!purchasedDonateItems.contains(eggName)) {
            purchasedDonateItems.add(eggName);
            playerService.addItem(gamePlayer, eggName, 1);
        }

        switch (eggName) {
            case "certain-egg-love" -> gamePlayer.getQuests().raiseCompletedQuestAmount("cupid");
            case "certain-egg-easter" -> gamePlayer.getQuests().raiseCompletedQuestAmount("easter-bunny");
        }
    }

}
