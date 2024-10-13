package dev.matswuuu.beeswarm.item.special.microconverter;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.structure.instantconverter.InstantConverterManager;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseMicroConverterListener {

    InstantConverterManager instantConverterManager;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<MicroConverter> event) {
        var user = event.getGamePlayer();
        var pollen = user.getPollen();

        if (instantConverterManager.convert(user))
            new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, pollen).callEvent();
        else event.setAmount(0);
    }
}
