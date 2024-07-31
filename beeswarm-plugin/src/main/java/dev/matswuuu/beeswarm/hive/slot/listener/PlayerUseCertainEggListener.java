package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEgg;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEggService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.UserUtil;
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
public class PlayerUseCertainEggListener implements Listener {

    CertainEggService certainEggService;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<CertainEgg> event) {
        var user = event.getGamePlayer();
        var item = event.getItem();
        var index = event.getIndex();
        var bee = user.getBees().get(index);

        var uniqueBees = UserUtil.countUniqueBees(user);

        if (bee == null) certainEggService.hatch(item, user, index);
        else certainEggService.transform(item, user, index, bee);

        new UserCompleteTaskEvent(user, QuestRequirement.DISCOVER_BEE_TYPE,
                UserUtil.countUniqueBees(user) - uniqueBees).callEvent();
    }

}
