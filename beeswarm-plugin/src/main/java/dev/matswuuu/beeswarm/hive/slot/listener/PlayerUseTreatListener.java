package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.base.treat.Treat;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseTreatListener implements Listener {

    UserRepository userRepository;
    UserService userService;
    BeeService beeService;

    @EventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent event) {
        if (!(event.getItem() instanceof Treat treat)) return;

        var user = event.getGamePlayer();
        var bee = user.getBees().get(event.getIndex());
        var amount = event.getAmount();

        beeService.feed(user, bee, treat, amount);
        userService.complete(user, QuestRequirement.FEED_TREAT_TO_BEE,
                Map.of(treat.getName(), (long) amount));

        userRepository.changeItemAmount(user, treat, -amount);
    }

}
