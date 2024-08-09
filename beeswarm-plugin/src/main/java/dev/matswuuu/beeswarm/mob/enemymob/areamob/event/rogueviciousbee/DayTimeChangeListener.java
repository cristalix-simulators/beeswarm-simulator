package dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee;

import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DayTimeChangeListener implements Listener {

    @EventHandler
    public void onDay(DayTimeChangeEvent event) {

    }

    @EventHandler
    public void onNight(DayTimeChangeEvent event) {

    }

}
