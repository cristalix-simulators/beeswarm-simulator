package dev.matswuuu.beeswarm.item.modifier.listener;

import dev.matswuuu.beeswarm.item.modifier.ItemModifierMenu;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractBlacksmithEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    ItemModifierMenu itemModifierMenu;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (!npc.hasMetadata("blacksmith")) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        itemModifierMenu.openSelection(gamePlayer);
    }

}
