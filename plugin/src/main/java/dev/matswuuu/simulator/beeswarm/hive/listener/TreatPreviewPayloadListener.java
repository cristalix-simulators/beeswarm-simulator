package dev.matswuuu.simulator.beeswarm.hive.listener;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.BeeService;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.hive.TreatPreviewPayload;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.beeswarm.treat.TreatService;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public class TreatPreviewPayloadListener implements PayloadListener<TreatPreviewPayload> {

    private final MessageService messageService;
    private final BeeService beeService;
    private final TreatService treatService;

    public TreatPreviewPayloadListener(MessageService messageService,
                                       BeeService beeService,
                                       TreatService treatService) {
        this.messageService = messageService;
        this.beeService = beeService;
        this.treatService = treatService;
    }

    @Override
    public @NotNull String getChannel() {
        return TreatPreviewPayload.REQUEST_CHANNEL;
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull TreatPreviewPayload payload) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        BigNumber quantity = payload.getQuantity();

        Bee bee = simulatorPlayer.getHiveSlot(payload.getSlotId())
                .map(HiveSlot::getBee)
                .orElseThrow(() -> new IllegalStateException("Bee not found"));
        Treat treat = simulatorPlayer.getInventory().<Treat>getItem(payload.getTreatName())
                .orElseThrow(() -> new IllegalStateException("Treat not found"));
        BigNumber newXp = bee.getXp().add(treatService.getFeedXp(treat, quantity));

        var response = new TreatPreviewPayload(payload.getSlotId(), payload.getTreatName(), payload.getQuantity());
        response.setXp(bee.getXp());
        response.setNewXp(newXp);
        response.setLevel(bee.getLevel());
        response.setNewLevel(beeService.getLevel(simulatorPlayer, newXp));
        messageService.send(player, TreatPreviewPayload.RESPONSE_CHANNEL, response);
    }

}
