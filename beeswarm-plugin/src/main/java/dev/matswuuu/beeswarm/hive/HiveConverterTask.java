package dev.matswuuu.beeswarm.hive;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Scheduler(period = 12)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HiveConverterTask implements Runnable {

    GamePlayerService gamePlayerService;
    Cache<UUID, Integer> attempts = CacheBuilder.newBuilder()
            .expireAfterWrite(10, TimeUnit.SECONDS)
            .build();

    private void convert(User user, Bee bee) {
        var stats = user.getStats();
        var honey = (long) (bee.getProductionAmount() * stats.get(Stats.CONVERT_RATE)) *
                stats.get(Stats.HONEY_PER_POLLEN) * (bee.isGifted() ? 1.5 : 1);
        honey = Math.min(honey, user.getPollen());

        var pollen = user.getPollen() - honey;
        user.setHoney(user.getHoney() + honey);
        user.getLeaderboardData().merge(LeaderboardKey.TOTAL_HONEY, (long) honey, Long::sum);

        new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, honey).callEvent();

        if (pollen < 1) {
            new PlayerStartNextGuideStageEvent(user.getPlayer(), 3).callEvent();

            user.setConverting(false);
            ModTransferManager.get().send(ModTransferChannel.HIVE_CONVERT, user, false);
            user.setPollen(0);
        } else {
            user.setPollen(pollen);
        }
    }

    @Override
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            if (!user.isConverting()) continue;

            var uuid = user.getId();
            var hasSubscription = user.getSubscriptions().containsKey("honey_speed");

            var attempt = attempts.asMap().getOrDefault(uuid, 0);
            for (var b : user.getBees())
                if (b != null && (attempt == 1 || hasSubscription)) convert(user, b);
            attempts.put(uuid, attempt == 1 ? 0 : attempt + 1);
        }
    }

}
