package dev.matswuuu.beeswarm.battlepass.listener;

import dev.matswuuu.sprukkit.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.wada.menu.battlepass.commad.BattlePassMenuCommand;
import dev.matswuuu.sprukkit.wada.menu.donate.commad.DonateMenuCommand;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcBattlePassEventListener {

    BattlePassMenuCommand menuCommand;

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        if (event.getNpc().hasMetadata("battle-pass")) {
            menuCommand.execute(event.getPlayer());
        }
    }

}
