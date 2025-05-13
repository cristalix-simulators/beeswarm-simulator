package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.event.core.donate.PlayerSucceedDonateEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.wada.util.Color;

@Component
@Slf4j
public class PlayerSucceedDonateEventListener
        implements BukkitEventListener<PlayerSucceedDonateEvent> {

    @Override
    public void onEvent(PlayerSucceedDonateEvent event) {
        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var amount = event.getAmount();
        log.info("{} bought {}, amount: {}", player.getUniqueId(), event.getItemKey(), amount);

        var humanDescription = event.getItemProperties().getHumanDescription();
        MessageUtil.sendMessage(gamePlayer, Color.LIGHT_GREEN,
                I18N.BEESWARM_DONATE_MESSAGE_SUCCESS, humanDescription, amount);
    }

}
