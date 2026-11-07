package dev.matswuuu.simulator.beeswarm.sprout.listener;

import dev.matswuuu.simulator.beeswarm.sprout.SproutService;
import dev.matswuuu.simulator.beeswarm.sprout.glossary.SproutGlossaryMenuPayload;
import dev.matswuuu.simulator.glossary.GlossaryMenu;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

/**
 * Opens the sprout glossary on the sprout whose block the player right-clicked.
 */
public class PlayerInteractSproutEventListener implements Listener {

    private final SproutService sproutService;
    private final GlossaryMenu glossaryMenu;

    public PlayerInteractSproutEventListener(SproutService sproutService,
                                             GlossaryMenu glossaryMenu) {
        this.sproutService = sproutService;
        this.glossaryMenu = glossaryMenu;
    }

    @EventHandler
    public void onEvent(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        SimulatorPlayer simulatorPlayer = player.getBungeePlayer();
        sproutService.getSprout(event.getClickedBlock())
                .ifPresent(sprout -> glossaryMenu.open(
                        simulatorPlayer, SproutGlossaryMenuPayload.CATEGORY, sprout.getName()));
    }

}
