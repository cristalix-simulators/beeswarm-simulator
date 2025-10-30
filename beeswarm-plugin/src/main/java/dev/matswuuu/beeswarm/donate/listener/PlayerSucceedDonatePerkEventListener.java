package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.perk.PerkService;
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
public class PlayerSucceedDonatePerkEventListener
        implements BukkitEventListener<PlayerSucceedDonateEvent> {

    PerkService perkService;

    @Override
    public void onEvent(PlayerSucceedDonateEvent event) {
        var itemProperties = event.getItemProperties();
        if (itemProperties.getCategory() != TransactionCategory.GAME_ITEM) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var itemKey = event.getItemKey();

        if (perkService.getPerkProperties(itemKey) != null) {
            perkService.addPerk(gamePlayer, itemKey);
        } else if (itemKey.equals("modifier-slot")) {
            gamePlayer.getPurchasedDonateItems().add("modifier-slot");
        }
    }

}
