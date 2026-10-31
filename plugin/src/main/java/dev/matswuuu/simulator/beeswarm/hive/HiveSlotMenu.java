package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.BeeService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class HiveSlotMenu {

    private final MessageService messageService;
    private final BeeService beeService;

    public HiveSlotMenu(MessageService messageService, BeeService beeService) {
        this.messageService = messageService;
        this.beeService = beeService;
    }

    public void open(BeeSwarmPlayer simulatorPlayer, int slotId) {
        Optional<HiveSlot> ownedSlot = simulatorPlayer.getHiveSlot(slotId);
        if (ownedSlot.isEmpty()) {
            NotificationService.fail(simulatorPlayer, "§cСлот недоступен!");
            return;
        }

        HiveSlot hiveSlot = ownedSlot.get();
        Bee occupantBee = hiveSlot.getBee();

        var payload = new OpenHiveSlotMenuPayload();
        payload.setSlotId(slotId);
        if (occupantBee != null) {
            payload.setOccupantBee(occupantBee);
            BigNumber nextLevelXp = beeService.getLevelXp(occupantBee.getLevel() + 1);
            payload.setNextLevelXp(nextLevelXp);
        }

        messageService.send(simulatorPlayer.getPlayer(), OpenHiveSlotMenuPayload.CHANNEL, payload);
    }

}
