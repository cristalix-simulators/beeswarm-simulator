package dev.matswuuu.simulator.beeswarm.blender.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.blender.BlenderMenu;
import dev.matswuuu.simulator.beeswarm.blender.BlenderService;
import dev.matswuuu.simulator.beeswarm.blender.BlenderSpeedupPayload;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * Speeds up the running blender craft, then refreshes the blender menu whether it was sped up or not.
 */
public class BlenderSpeedupPayloadListener implements PayloadListener<BlenderSpeedupPayload> {

    private final BlenderService blenderService;
    private final BlenderMenu blenderMenu;

    public BlenderSpeedupPayloadListener(BlenderService blenderService, BlenderMenu blenderMenu) {
        this.blenderService = blenderService;
        this.blenderMenu = blenderMenu;
    }

    @Override
    public @NotNull String getChannel() {
        return BlenderSpeedupPayload.CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull BlenderSpeedupPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        blenderService.speedup(simulatorPlayer, payload.getItemName());
        blenderMenu.open(simulatorPlayer);
    }

}
