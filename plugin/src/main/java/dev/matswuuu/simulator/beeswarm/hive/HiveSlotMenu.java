package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

public class HiveSlotMenu {

    private final MessageService messageService;

    public HiveSlotMenu(MessageService messageService) {
        this.messageService = messageService;
    }

    public void open(BeeSwarmPlayer simulatorPlayer, int slotId) {
        Bee occupantBee = simulatorPlayer.getHiveSlot(slotId)
                .map(HiveSlot::getBee)
                .orElse(null);
        var payload = new OpenHiveSlotMenuPayload(slotId, occupantBee);
        messageService.send(simulatorPlayer.getPlayer(), OpenHiveSlotMenuPayload.CHANNEL, payload);
    }

}
