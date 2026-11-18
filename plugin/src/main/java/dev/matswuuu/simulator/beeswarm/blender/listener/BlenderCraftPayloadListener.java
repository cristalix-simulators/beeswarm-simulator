package dev.matswuuu.simulator.beeswarm.blender.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.blender.BlenderCraftPayload;
import dev.matswuuu.simulator.beeswarm.blender.BlenderMenu;
import dev.matswuuu.simulator.beeswarm.blender.BlenderService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * Starts a blender craft, then refreshes the blender menu whether it started or not.
 */
public class BlenderCraftPayloadListener implements PayloadListener<BlenderCraftPayload> {

    private final BlenderService blenderService;
    private final BlenderMenu blenderMenu;

    public BlenderCraftPayloadListener(BlenderService blenderService, BlenderMenu blenderMenu) {
        this.blenderService = blenderService;
        this.blenderMenu = blenderMenu;
    }

    @Override
    public @NotNull String getChannel() {
        return BlenderCraftPayload.CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull BlenderCraftPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        blenderService.craft(simulatorPlayer, payload.getItemName(), payload.getQuantity());
        blenderMenu.open(simulatorPlayer);
    }

}
