package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.base.egg.Egg;
import dev.matswuuu.beeswarm.item.base.egg.EggManager;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseEggListener implements Listener {

    EggManager eggManager;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<Egg> event) {
        var user = event.getGamePlayer();
        var item = event.getItem();
        var index = event.getIndex();
        var bee = user.getBees().get(index);

        var uniqueBees = UserUtil.countUniqueBees(user);

        if (bee == null) eggManager.hatch(item, user, index);
        else eggManager.transform(item, user, index, bee);

        new UserCompleteTaskEvent(user, QuestRequirement.DISCOVER_BEE_TYPE,
                UserUtil.countUniqueBees(user) - uniqueBees).callEvent();
    }

}
