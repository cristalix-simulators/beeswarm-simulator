package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.listener;

import dev.matswuuu.beeswarm.entity.mob.event.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.RogueViciousBee;
import dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.RogueViciousBeeManager;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobDefeatedRogueViciousBeeEventListener
        implements BukkitEventListener<EventMobDefeatedEvent> {

    RogueViciousBeeManager rogueViciousBeeManager;

    @Override
    public void onEvent(EventMobDefeatedEvent event) {
        if (event.getMob() instanceof RogueViciousBee rogueViciousBee) {
            rogueViciousBeeManager.defeatViciousBee(rogueViciousBee);
        }
    }

}
