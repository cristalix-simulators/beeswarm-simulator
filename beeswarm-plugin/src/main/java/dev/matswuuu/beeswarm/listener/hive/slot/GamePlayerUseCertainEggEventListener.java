package dev.matswuuu.beeswarm.listener.hive.slot;

import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEgg;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEggManager;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerUseCertainEggEventListener {

    CertainEggManager certainEggManager;

    @GenericEventHandler
    public void onPlayerUseSlotItem(UserUseSlotItemEvent<CertainEgg> event) {
        var user = event.getGamePlayer();
        var item = event.getItem();
        var index = event.getIndex();
        var bee = user.getBees().get(index);

        var uniqueBees = GamePlayerUtil.countUniqueBees(user);

        if (bee == null) certainEggManager.hatch(item, user, index);
        else certainEggManager.transform(item, user, index, bee);

        new UserCompleteTaskEvent(user, QuestRequirement.DISCOVER_BEE_TYPE,
                GamePlayerUtil.countUniqueBees(user) - uniqueBees).callEvent();
    }

}
