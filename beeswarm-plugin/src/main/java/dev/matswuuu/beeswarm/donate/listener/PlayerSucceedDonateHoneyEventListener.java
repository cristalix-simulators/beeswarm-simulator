package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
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
public class PlayerSucceedDonateHoneyEventListener
        implements BukkitEventListener<PlayerSucceedDonateEvent> {

    BeeSwarmGamePlayerService playerService;

    @Override
    public void onEvent(PlayerSucceedDonateEvent event) {
        var itemProperties = event.getItemProperties();
        if (itemProperties.getCategory() != TransactionCategory.GAME_CURRENCY) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        playerService.addHoney(gamePlayer, event.getAmount());
    }

}
