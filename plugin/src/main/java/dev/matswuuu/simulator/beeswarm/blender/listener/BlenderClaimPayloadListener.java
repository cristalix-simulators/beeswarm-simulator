package dev.matswuuu.simulator.beeswarm.blender.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.blender.BlenderClaimPayload;
import dev.matswuuu.simulator.beeswarm.blender.BlenderMenu;
import dev.matswuuu.simulator.beeswarm.blender.BlenderService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * Claims the finished items of the running blender craft, then refreshes the blender menu whether
 * any were given or not.
 */
public class BlenderClaimPayloadListener implements PayloadListener<BlenderClaimPayload> {

    private final BlenderService blenderService;
    private final BlenderMenu blenderMenu;

    public BlenderClaimPayloadListener(BlenderService blenderService, BlenderMenu blenderMenu) {
        this.blenderService = blenderService;
        this.blenderMenu = blenderMenu;
    }

    @Override
    public @NotNull String getChannel() {
        return BlenderClaimPayload.CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull BlenderClaimPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        blenderService.claim(simulatorPlayer, payload.getItemName());
        blenderMenu.open(simulatorPlayer);
    }

}
