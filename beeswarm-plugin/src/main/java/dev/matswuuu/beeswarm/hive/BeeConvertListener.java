package dev.matswuuu.beeswarm.hive;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BeeConvertListener {

    GuideService guideService;

    Cache<UUID, Map<Integer, Long>> cooldowns = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.MINUTES)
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

        if (user.getGuideState().getCurrentNpc() == 3)
            guideService.start(user, 4);

        if (pollen < 1) {
            user.setConverting(false);
            ModTransferManager.get().send(ModTransferChannel.HIVE_CONVERT, user, false);
            user.setPollen(0);
        } else {
            user.setPollen(pollen);
        }
    }

    @MessageHandler(ModTransferChannel.HIVE_BEE_CONVERTED_HONEY)
    public void onBeeConvertHoney(@Sender User user, int beeIndex) {
        var uuid = user.getId();
        var hasSubscription = user.getSubscriptions().containsKey("honey_speed");
        var bee = user.getBees().get(beeIndex);

        var map = cooldowns.getIfPresent(uuid);
        var current = System.currentTimeMillis();

        if (map == null) {
            map = new HashMap<>();
            convert(user, bee);
        } else {
            var next = map.getOrDefault(beeIndex, 0L);

            if (hasSubscription) next =- 3_000L;
            if (next < current) {
                convert(user, bee);
                map.put(beeIndex, current + 6_000);
            }
        }

        cooldowns.put(uuid, map);
    }

}
