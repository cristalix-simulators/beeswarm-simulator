package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.item.base.egg.Egg;
import dev.matswuuu.beeswarm.item.base.egg.EggService;
import dev.matswuuu.beeswarm.user.UserRepository;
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
public class PlayerUseEggListener implements Listener {

    UserRepository userRepository;
    EggService eggService;

    @EventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent event) {
        if (!(event.getItem() instanceof Egg egg)) return;

        var user = event.getGamePlayer();
        var index = event.getIndex();
        var bee = user.getBees().get(index);

        if (bee == null) eggService.hatch(egg, user, index);
        else eggService.transform(egg, user, index, bee);

        userRepository.changeItemAmount(user, egg, -event.getAmount());
    }

}
