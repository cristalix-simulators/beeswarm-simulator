package dev.matswuuu.simulator.beeswarm.instantconverter.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConvertPayload;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverterService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * Converts the player's pollen once they confirm the instant converter menu.
 */
public class InstantConvertPayloadListener implements PayloadListener<InstantConvertPayload> {

    private final InstantConverterService instantConverterService;

    public InstantConvertPayloadListener(InstantConverterService instantConverterService) {
        this.instantConverterService = instantConverterService;
    }

    @Override
    public @NotNull String getChannel() {
        return InstantConvertPayload.CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull InstantConvertPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        instantConverterService.convert(simulatorPlayer, payload.getItemName());
    }

}
