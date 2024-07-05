package org.matswuuu.hive;

import dev.matswuuu.scheduler.Scheduler;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.guide.GuideService;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;

@Scheduler(period = 20 * 5)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HiveConverterTask implements Runnable {

    UserDataService userDataService;
    GuideService guideService;

    private void convert(User user, Bee bee) {
        var stats = user.getStats();
        var honey = (long) (bee.getProductionAmount() * stats.get(Stats.CONVERT_RATE)) *
                stats.get(Stats.HONEY_PER_POLLEN) * (bee.isGifted() ? 1.5 : 1);

        var pollen = user.getPollen() - honey;
        user.setHoney(user.getHoney() + honey);

        if (pollen < 1) {
            guideService.sendNextPath(user.getPlayer(), 3);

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
            for (var b : user.getBees().values())
                if ((b != null) && (hasSubscription || random.nextInt() < 75)) convert(user, b);
        }
    }

}
