package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.command.screen.OpenDonateScreenCommand;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerRightClickNpcDonateEventListener {

    OpenDonateScreenCommand donateCommand;

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        if (!event.getNpc().hasMetadata("donate-screen")) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        donateCommand.execute(gamePlayer, false);
    }

}
