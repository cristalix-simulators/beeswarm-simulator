package dev.matswuuu.beeswarm.listener.mob.event.vicious;

import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike.SmallSpikeToken;
import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.beeswarm.service.mob.event.RogueViciousBeeService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DayTimeChangeNightViciousBeeEventListener {

    RogueViciousBeeService rogueViciousBeeService;

    @GenericEventHandler
    public void onEvent(DayTimeChangeEvent event) {
//        var spikeToken = SmallSpikeToken.builder()
//                .name()
//                .location()
//                .build();

    }

}
