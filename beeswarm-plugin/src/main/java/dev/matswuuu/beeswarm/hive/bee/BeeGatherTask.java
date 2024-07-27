package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.user.UserService;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;

@Scheduler(period = 20 * 3)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BeeGatherTask implements Runnable {

    GamePlayerService gamePlayerService;
    UserService userService;
    FieldService fieldService;

    @Override
    public void run() {
        var random = new Random();
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var field = fieldService.getField(user);
            if (field == null || !user.getTargetMobs().isEmpty()) continue;

            for (var bee : user.getBees())
                if (bee != null && random.nextBoolean()) gather(user, bee, field.getRandomFlowerBlock());
        }
    }

    private void gather(User user, Bee bee, FlowerBlock fb) {
        var pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN) *
                (bee.isGifted() ? 1.5 : 1);
        userService.collectPollen(user, fb, pollen);
    }

}
