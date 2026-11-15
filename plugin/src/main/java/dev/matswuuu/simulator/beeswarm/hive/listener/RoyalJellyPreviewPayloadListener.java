package dev.matswuuu.simulator.beeswarm.hive.listener;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.hive.RoyalJellyPreviewPayload;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJelly;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJellyService;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class RoyalJellyPreviewPayloadListener implements PayloadListener<RoyalJellyPreviewPayload> {

    private final MessageService messageService;
    private final RoyalJellyService royalJellyService;

    public RoyalJellyPreviewPayloadListener(MessageService messageService, RoyalJellyService royalJellyService) {
        this.messageService = messageService;
        this.royalJellyService = royalJellyService;
    }

    @Override
    public @NotNull String getChannel() {
        return RoyalJellyPreviewPayload.REQUEST_CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull RoyalJellyPreviewPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();

        simulatorPlayer.getHiveSlot(payload.getSlotId())
                .orElseThrow(() -> new IllegalStateException("Hive slot not found"));
        RoyalJelly royalJelly = simulatorPlayer.getInventory().<RoyalJelly>getItem(payload.getJellyName())
                .orElseThrow(() -> new IllegalStateException("Royal jelly not found"));
        RoyalJellyService.Preview preview = royalJellyService.preview(
                royalJelly, payload.getSettings(), payload.getQuantity());

        var response = new RoyalJellyPreviewPayload(payload.getSlotId(), payload.getJellyName(),
                payload.getQuantity(), payload.getSettings());
        response.setProbabilities(preview.probabilities());
        response.setExpectedSpent(preview.expectedSpent());
        messageService.send(player, RoyalJellyPreviewPayload.RESPONSE_CHANNEL, response);
    }

}
