package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.command.screen.OpenDonateScreenCommand;
import dev.matswuuu.sprukkit.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcDonateEventListener {

    OpenDonateScreenCommand donateCommand;

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        if (event.getNpc().hasMetadata("donate-screen")) {
            donateCommand.execute(event.getPlayer());
        }
    }

}
