package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.event.effect.EffectEndEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EffectScheduled {

    GamePlayerService gamePlayerService;
    SchedulerService schedulerService;

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void checkEnd() {
        for (var user : gamePlayerService.<User>getOnlineGamePlayers()) {
            for (var effect : user.getEffects().values()) {
                if (effect.isEnded()) {
                    schedulerService.runTask(() -> new EffectEndEvent<>(user, effect).callEvent());
                }
            }
        }
    }

}