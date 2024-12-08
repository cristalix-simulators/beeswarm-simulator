package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.message.CursorMessageManager;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Scheduler(period = 50)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BeeGatherTask implements Runnable {

    GamePlayerService gamePlayerService;
    PollenManager pollenManager;
    FieldService fieldService;
    CursorMessageManager cursorMessageManager;

    @Override
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var field = fieldService.getField(user);
            if (field == null || !user.getTargetMobs().isEmpty()) continue;

            for (var bee : user.getBees())
                if (bee != null) gather(user, bee, field.getRandomFlowerBlock());
        }
    }

    private void gather(User user, Bee bee, FlowerBlock fb) {
        var pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN) *
                (bee.isGifted() ? 1.5 : 1);

        var hasSubscription = user.getSubscriptions().containsKey("double_pollen");
        if (hasSubscription) pollen *= 2;
        var pollenAndHoney = pollenManager.collectPollen(user, fb, pollen);
        cursorMessageManager.send(user, pollenAndHoney[0], pollenAndHoney[1]);
    }

}
