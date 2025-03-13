package dev.matswuuu.beeswarm.listener.mob.event.vicious;

import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike.SmallSpikeToken;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.service.mob.event.RogueViciousBeeService;
import dev.matswuuu.beeswarm.service.mob.event.spike.ViciousBeeSpawnSpikeService;
import dev.matswuuu.beeswarm.service.time.DayTimeService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DayTimeChangeNightViciousBeeEventListener {

    ViciousBeeSpawnSpikeService spawnSpikeService;
    DayTimeService dayTimeService;

    @GenericEventHandler
    public void onEvent(DayTimeChangeEvent event) {
        if (event.isDay()) return;

        var lifeTime = dayTimeService.getMillisUntilDay();
        spawnSpikeService.spawnSpike(lifeTime);
    }

}
