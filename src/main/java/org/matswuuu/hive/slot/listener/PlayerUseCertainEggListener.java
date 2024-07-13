package org.matswuuu.hive.slot.listener;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.hive.UserUseSlotItemEvent;
import org.matswuuu.item.base.egg.certain.CertainEgg;
import org.matswuuu.item.base.egg.certain.CertainEggService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseCertainEggListener implements Listener {

    UserRepository userRepository;
    CertainEggService certainEggService;

    @EventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent event) {
        if (!(event.getItem() instanceof CertainEgg egg)) return;

        var user = event.getGamePlayer();
        var index = event.getIndex();
        var bee = user.getBees().get(index);

        if (bee == null) certainEggService.hatch(egg, user, index);
        else certainEggService.transform(egg, user, index, bee);

        userRepository.changeItemAmount(user, egg, -event.getAmount());
    }

}
