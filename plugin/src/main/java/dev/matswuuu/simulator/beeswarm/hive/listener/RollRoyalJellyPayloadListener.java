package dev.matswuuu.simulator.beeswarm.hive.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotMenu;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotService;
import dev.matswuuu.simulator.beeswarm.hive.RollRoyalJellyPayload;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJelly;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJellyRollSettings;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJellyService;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

public class RollRoyalJellyPayloadListener implements PayloadListener<RollRoyalJellyPayload> {

    private final RoyalJellyService royalJellyService;
    private final HiveSlotMenu hiveSlotMenu;
    private final HiveSlotService hiveSlotService;

    public RollRoyalJellyPayloadListener(RoyalJellyService royalJellyService,
                                         HiveSlotMenu hiveSlotMenu,
                                         HiveSlotService hiveSlotService) {
        this.royalJellyService = royalJellyService;
        this.hiveSlotMenu = hiveSlotMenu;
        this.hiveSlotService = hiveSlotService;
    }

    @Override
    public @NotNull String getChannel() {
        return RollRoyalJellyPayload.CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull RollRoyalJellyPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        int slotId = payload.getSlotId();

        HiveSlot slot = simulatorPlayer.getHiveSlot(slotId)
                .orElseThrow(() -> new IllegalStateException("Hive slot not found"));
        RoyalJelly royalJelly = simulatorPlayer.getInventory().<RoyalJelly>getItem(payload.getJellyName())
                .orElseThrow(() -> new IllegalStateException("Royal jelly not found"));
        RoyalJellyRollSettings settings = Objects.requireNonNullElseGet(
                payload.getSettings(), RoyalJellyRollSettings::new);
        if (royalJellyService.rollJelly(simulatorPlayer, slot, royalJelly, settings, payload.getQuantity())) {
            hiveSlotService.updateSlotVisual(simulatorPlayer, slotId);
        }
        hiveSlotMenu.open(simulatorPlayer, slotId);
    }

}
