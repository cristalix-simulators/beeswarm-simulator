package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.amulet.menu.AmuletUpgradeMenu;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.dialog.data.Dialog;
import gg.cristalix.wada.component.dialog.data.DialogAnswer;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractEventAmuletEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    AmuletUpgradeMenu upgradeMenu;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (!npc.hasMetadata("amulet-master")) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        upgradeMenu.open(gamePlayer);
    }

}
