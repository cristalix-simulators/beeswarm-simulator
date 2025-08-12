package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.hive.slot.HiveSlotMenu;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractHiveSlotEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    HiveSlotService hiveSlotService;
    HiveSlotMenu hiveSlotMenu;

    @Override
    public void onEvent(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var beeIndex = hiveSlotService.getIndex(event.getClickedBlock());
        if (beeIndex != -1) {
            hiveSlotMenu.open(gamePlayer, beeIndex);
        }
    }

}
