package dev.matswuuu.simulator.beeswarm.hive.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.hive.ClickHiveSlotPayload;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotMenu;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class ClickHiveSlotPayloadListener implements PayloadListener<ClickHiveSlotPayload> {

    private final HiveSlotMenu hiveSlotMenu;

    public ClickHiveSlotPayloadListener(HiveSlotMenu hiveSlotMenu) {
        this.hiveSlotMenu = hiveSlotMenu;
    }

    @Override
    public @NotNull String getChannel() {
        return ClickHiveSlotPayload.CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull ClickHiveSlotPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        hiveSlotMenu.open(simulatorPlayer, payload.getSlotId());
    }

}
