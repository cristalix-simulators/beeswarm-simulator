package org.matswuuu.item.craftable.usable.boostitem;

import dev.matswuuu.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.user.effect.UserEffectEndEvent;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EffectTimer extends BukkitRunnable {

    UserDataService userDataService;
    BoostItemManager boostItemManager;

    @Override
    public void run() {
        var current = System.currentTimeMillis();

        for (var user : userDataService.getOnlineUsers()) {
            for (var container : Set.copyOf(boostItemManager.getUserEffects(user).values())) {
                var effect = container.getEffect();

                if (container.getStart() < current - effect.getDuration() * 1_000L)
                    new UserEffectEndEvent(user, container).callEvent();
            }
        }
    }

}