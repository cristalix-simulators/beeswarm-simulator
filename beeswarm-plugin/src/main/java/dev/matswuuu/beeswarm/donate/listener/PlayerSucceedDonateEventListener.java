package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.core.donate.event.PlayerSucceedDonateEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.color.palette.Palette;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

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
        MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT,
                I18N.BEESWARM_DONATE_MESSAGE_SUCCESS, humanDescription, amount);
    }

}
