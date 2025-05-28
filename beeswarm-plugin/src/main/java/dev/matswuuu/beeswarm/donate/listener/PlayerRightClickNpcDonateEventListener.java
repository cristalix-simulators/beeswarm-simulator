package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.sprukkit.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.wada.menu.donate.commad.DonateMenuCommand;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcDonateEventListener {

    DonateMenuCommand donateMenuCommand;

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        if (event.getNpc().hasMetadata("donate-screen")) {
            donateMenuCommand.execute(event.getPlayer());
        }
    }

}
