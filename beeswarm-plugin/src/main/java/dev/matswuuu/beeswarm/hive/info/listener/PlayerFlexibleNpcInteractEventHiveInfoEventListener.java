package dev.matswuuu.beeswarm.hive.info.listener;

import dev.matswuuu.beeswarm.hive.info.HiveInfoMenu;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractEventHiveInfoEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    HiveInfoMenu hiveInfoMenu;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (!npc.hasMetadata("hive-info")) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        hiveInfoMenu.open(gamePlayer);
    }

}
