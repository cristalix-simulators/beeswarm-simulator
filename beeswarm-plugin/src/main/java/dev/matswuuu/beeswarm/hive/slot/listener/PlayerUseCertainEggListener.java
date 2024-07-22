package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEgg;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEggService;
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
