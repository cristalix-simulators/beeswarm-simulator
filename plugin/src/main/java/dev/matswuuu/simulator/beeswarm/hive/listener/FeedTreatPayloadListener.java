package dev.matswuuu.simulator.beeswarm.hive.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.hive.FeedTreatPayload;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotMenu;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.beeswarm.treat.TreatService;
import dev.matswuuu.simulator.number.BigNumber;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class FeedTreatPayloadListener implements PayloadListener<FeedTreatPayload> {

    private final TreatService treatService;
    private final HiveSlotMenu hiveSlotMenu;
    private final HiveSlotService hiveSlotService;

    public FeedTreatPayloadListener(TreatService treatService,
                                    HiveSlotMenu hiveSlotMenu,
                                    HiveSlotService hiveSlotService) {
        this.treatService = treatService;
        this.hiveSlotMenu = hiveSlotMenu;
        this.hiveSlotService = hiveSlotService;
    }

    @Override
    public @NotNull String getChannel() {
        return FeedTreatPayload.CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull FeedTreatPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        int slotId = payload.getSlotId();
        BigNumber quantity = payload.getQuantity();

        Bee bee = simulatorPlayer.getHiveSlot(slotId)
                .map(HiveSlot::getBee)
                .orElseThrow(() -> new IllegalStateException("Bee not found"));
        Treat treat = simulatorPlayer.getInventory().<Treat>getItem(payload.getTreatName())
                .orElseThrow(() -> new IllegalStateException("Treat not found"));
        if (treatService.feedBee(simulatorPlayer, bee, treat, quantity)) {
            hiveSlotService.updateSlotVisual(simulatorPlayer, slotId);
        }
        hiveSlotMenu.open(simulatorPlayer, slotId);
    }

}
