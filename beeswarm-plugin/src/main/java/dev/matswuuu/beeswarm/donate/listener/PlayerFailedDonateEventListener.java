package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.core.donate.event.PlayerFailedDonateEvent;
import dev.matswuuu.sprukkit.core.donate.event.PlayerSucceedDonateEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.util.Color;

@Component
@Slf4j
public class PlayerFailedDonateEventListener
        implements BukkitEventListener<PlayerFailedDonateEvent> {

    @Override
    public void onEvent(PlayerFailedDonateEvent event) {
        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        MessageUtil.sendMessage(gamePlayer, Color.LIGHT_GREEN,
                I18N.BEESWARM_DONATE_MESSAGE_FAIL, event.getErrorMessage());
    }

}
