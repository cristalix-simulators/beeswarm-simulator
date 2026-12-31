package dev.matswuuu.simulator.beeswarm.blender.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.blender.BlenderCancelPayload;
import dev.matswuuu.simulator.beeswarm.blender.BlenderMenu;
import dev.matswuuu.simulator.beeswarm.blender.BlenderService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * Cancels the unfinished items of the running blender craft, then refreshes the blender menu
 * whether anything was cancelled or not.
 */
public class BlenderCancelPayloadListener implements PayloadListener<BlenderCancelPayload> {

    private final BlenderService blenderService;
    private final BlenderMenu blenderMenu;

    public BlenderCancelPayloadListener(BlenderService blenderService, BlenderMenu blenderMenu) {
        this.blenderService = blenderService;
        this.blenderMenu = blenderMenu;
    }

    @Override
    public @NotNull String getChannel() {
        return BlenderCancelPayload.CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull BlenderCancelPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        blenderService.cancel(simulatorPlayer, payload.getItemName());
        blenderMenu.open(simulatorPlayer);
    }

}
