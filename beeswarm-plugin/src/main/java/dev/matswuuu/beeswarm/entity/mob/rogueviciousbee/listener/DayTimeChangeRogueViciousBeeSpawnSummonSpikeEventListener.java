package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.listener;

import dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.RogueViciousBeeManager;
import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DayTimeChangeRogueViciousBeeSpawnSummonSpikeEventListener
        implements BukkitEventListener<DayTimeChangeEvent> {

    FieldService fieldService;
    RogueViciousBeeManager rogueViciousBeeManager;

    @Override
    public void onEvent(DayTimeChangeEvent event) {
        if (event.isDay()) return;
        var possibleFields = rogueViciousBeeManager.getSpawnFields();
        var field = fieldService.getField(RandomUtil.getRandomElement(possibleFields));
        rogueViciousBeeManager.spawnSummonSpike(field);
    }

}
