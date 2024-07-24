package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.event.user.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.scheduler.BukkitRunnable;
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