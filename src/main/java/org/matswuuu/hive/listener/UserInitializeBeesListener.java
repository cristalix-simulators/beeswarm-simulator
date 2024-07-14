package org.matswuuu.hive.listener;

import dev.matswuuu.event.gameplayer.GamePlayerInitializeEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserInitializeBeesListener implements Listener {

    BeeService beeService;
    SlotManager slotManager;

    @EventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var bees = user.getBees();
        for (int i = 0; i < bees.size(); i++) {
            var bee = bees.get(i);
            slotManager.getSlotData(bee, i).send("bss:create_slot", user);
            if (bee != null) {
                beeService.giftBee(user, bee, bee.isGifted());
                beeService.createEntity(user, bee);
            }
        }
    }

}
