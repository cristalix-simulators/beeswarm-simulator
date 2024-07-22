package dev.matswuuu.beeswarm.hive;

import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import dev.matswuuu.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;

@Scheduler(period = 20 * 5)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HiveConverterTask implements Runnable {

    UserDataService userDataService;

    private void convert(User user, Bee bee) {
        var stats = user.getStats();
        var honey = (long) (bee.getProductionAmount() * stats.get(Stats.CONVERT_RATE)) *
                stats.get(Stats.HONEY_PER_POLLEN) * (bee.isGifted() ? 1.5 : 1);

        var pollen = user.getPollen() - honey;
        user.setHoney(user.getHoney() + honey);

        if (pollen < 1) {
            new PlayerStartNextGuideStageEvent(user.getPlayer(), 3).callEvent();

            user.setConverting(false);
            new AdvancedModTransfer()
                    .writeBoolean(false)
                    .send("bss:convert", user);

            user.setPollen(0);
        } else {
            user.setPollen(pollen);
        }
    }

    @Override
    public void run() {
        var random = new Random();
        for (var user : userDataService.getOnlineUsers()) {
            if (!user.isConverting()) continue;

            var hasSubscription = user.getSubscriptions().containsKey("honey_speed");
            for (var b : user.getBees())
                if ((b != null) && (hasSubscription || random.nextInt() < 75)) convert(user, b);
        }
    }

}
