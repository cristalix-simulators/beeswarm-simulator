package dev.matswuuu.simulator.beeswarm.hive.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.egg.BeeEgg;
import dev.matswuuu.simulator.beeswarm.egg.EggService;
import dev.matswuuu.simulator.beeswarm.hive.ApplyEggPayload;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotMenu;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class ApplyEggPayloadListener implements PayloadListener<ApplyEggPayload> {

    private final EggService eggService;
    private final HiveSlotMenu hiveSlotMenu;
    private final HiveSlotService hiveSlotService;

    public ApplyEggPayloadListener(EggService eggService,
                                   HiveSlotMenu hiveSlotMenu,
                                   HiveSlotService hiveSlotService) {
        this.eggService = eggService;
        this.hiveSlotMenu = hiveSlotMenu;
        this.hiveSlotService = hiveSlotService;
    }

    @Override
    public @NotNull String getChannel() {
        return ApplyEggPayload.CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull ApplyEggPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        int slotId = payload.getSlotId();

        HiveSlot slot = simulatorPlayer.getHiveSlot(slotId)
                .orElseThrow(() -> new IllegalStateException("Hive slot not found"));
        BeeEgg egg = simulatorPlayer.getInventory().<BeeEgg>getItem(payload.getEggName())
                .orElseThrow(() -> new IllegalStateException("Bee egg not found"));
        if (eggService.applyEgg(simulatorPlayer, slot, egg)) {
            hiveSlotService.updateSlotVisual(simulatorPlayer, slotId);
        }
        hiveSlotMenu.open(simulatorPlayer, slotId);
    }

}
