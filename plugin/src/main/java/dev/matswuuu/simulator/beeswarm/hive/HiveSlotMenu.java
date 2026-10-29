package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.BeeService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;

public class HiveSlotMenu {

    private final MessageService messageService;
    private final BeeService beeService;

    public HiveSlotMenu(MessageService messageService, BeeService beeService) {
        this.messageService = messageService;
        this.beeService = beeService;
    }

    public void open(BeeSwarmPlayer simulatorPlayer, int slotId) {
        Bee occupantBee = simulatorPlayer.getHiveSlot(slotId)
                .map(HiveSlot::getBee)
                .orElse(null);
        // todo: if bee is null, open another menu

        BigNumber nextLevelXp = beeService.getLevelXp(occupantBee.getLevel() + 1);
        var payload = new OpenHiveSlotMenuPayload(slotId, occupantBee, nextLevelXp);
        messageService.send(simulatorPlayer.getPlayer(), OpenHiveSlotMenuPayload.CHANNEL, payload);
    }

}
