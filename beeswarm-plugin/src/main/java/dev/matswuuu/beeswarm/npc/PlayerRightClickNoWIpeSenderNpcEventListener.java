package dev.matswuuu.beeswarm.npc;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNoWIpeSenderNpcEventListener {

    ITransferService transferService;

    @GenericEventHandler
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (!(npc.hasMetadata("no-wipe-sender"))) return;
        var realm = RealmId.of(npc.getString("realm"));

        var playerId = event.getPlayer().getUniqueId();
        transferService.transfer(playerId, realm);
    }

}
