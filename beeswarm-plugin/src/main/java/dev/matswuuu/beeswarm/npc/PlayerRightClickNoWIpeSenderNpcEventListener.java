package dev.matswuuu.beeswarm.npc;

import dev.matswuuu.sprukkit.configuration.wada.npc.FlexibleNpcProperties;
import dev.matswuuu.sprukkit.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;
import ru.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNoWIpeSenderNpcEventListener {

    ITransferService transferService;

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        var npc = event.getNpc();
        if (!(npc.hasMetadata("no-wipe-sender"))) return;
        var realm = RealmId.of(npc.getString("realm"));

        var playerId = event.getPlayer().getUniqueId();
        transferService.transfer(playerId, realm);
    }

}
