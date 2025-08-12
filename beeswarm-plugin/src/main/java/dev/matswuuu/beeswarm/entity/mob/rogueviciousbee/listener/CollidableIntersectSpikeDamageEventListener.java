package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.listener;

import dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.DamageSpike;
import dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.RogueViciousBeeManager;
import dev.matswuuu.beeswarm.world.event.CollidableIntersectEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CollidableIntersectSpikeDamageEventListener
        implements BukkitEventListener<CollidableIntersectEvent> {

    RogueViciousBeeManager rogueViciousBeeManager;

    @Override
    public void onEvent(CollidableIntersectEvent event) {
        if (event.getCollidable() instanceof DamageSpike) {
            var gamePlayer = event.getGamePlayer();
            rogueViciousBeeManager.damage(gamePlayer);
        }
    }

}
