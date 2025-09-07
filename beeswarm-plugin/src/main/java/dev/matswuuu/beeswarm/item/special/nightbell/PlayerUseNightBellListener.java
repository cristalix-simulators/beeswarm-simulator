package dev.matswuuu.beeswarm.item.special.nightbell;

import dev.matswuuu.beeswarm.data.item.usable.NightBell;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.service.time.DayTimeService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerUseNightBellListener {

    DayTimeService timeService;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<NightBell> event) {
        timeService.setTime(12_250);
    }

}