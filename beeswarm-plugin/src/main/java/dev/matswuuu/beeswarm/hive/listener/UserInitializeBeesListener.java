package dev.matswuuu.beeswarm.hive.listener;

import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.hive.slot.SlotManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserInitializeBeesListener implements Listener {

    BeeService beeService;
    SlotManager slotManager;

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var bees = user.getBees();
        for (int i = 0; i < bees.size(); i++) {
            var bee = bees.get(i);
//            slotManager.getSlotData(bee, i).send("bss:create_slot", user);
//            if (bee != null) {
//                beeService.giftBee(user, bee, bee.isGifted());
//                beeService.createEntity(user, bee);
//            }
        }
    }

}
