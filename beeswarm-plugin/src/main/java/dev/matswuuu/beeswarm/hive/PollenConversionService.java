package dev.matswuuu.beeswarm.hive;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PollenConversionService {

    GuideService guideService;

    Cache<UUID, Map<Integer, Long>> cooldownMap = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.MINUTES)
            .build();

    public void convert(User user, Bee bee) {
        var stats = user.getStats();
        var hasSubscription = user.getSubscriptions().containsKey("honey_speed");

        var pollen = (long) (bee.getProductionAmount() *
                stats.get(Stats.CONVERT_RATE)) *
                (bee.isGifted() ? 1.5 : 1) *
                (hasSubscription ? 2 : 1);

        pollen = Math.min(pollen, user.getPollen());
        instantConvert(user, pollen);

        new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, pollen).callEvent();

        if (user.getGuideState().getCurrentNpc() == 3)
            guideService.start(user, 4);

        if (user.getPollen() < 1) {
            user.setConverting(false);
            ModTransferManager.get().send(ModTransferChannel.HIVE_CONVERT, user, false);
            user.setPollen(0);
        }
    }

    @SneakyThrows
    public Map<Integer, Long> getBeesCooldown(UUID uuid) {
        return cooldownMap.get(uuid, HashMap::new);
    }

    public void addBeeCooldown(UUID uuid, int beeIndex, long next) {
        var map = getBeesCooldown(uuid);
        map.put(beeIndex, next);
        cooldownMap.put(uuid, map);
    }

    public boolean instantConvert(User user, double pollen, boolean bypass) {
        if (!bypass && pollen == 0) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_POLLEN);
            return false;
        }

        var honey = pollen * user.getStats().get(Stats.HONEY_PER_POLLEN);

        new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, honey).callEvent();
        var userLeaderboardData = user.getLeaderboardData();
        userLeaderboardData.merge(LeaderboardKey.TOTAL_HONEY, (long) honey, Long::sum);

        user.setHoney(user.getHoney() + honey);
        user.setPollen(Math.max(user.getPollen() - pollen, 0));

        return true;
    }

    public boolean instantConvert(User user, double pollen) {
        return instantConvert(user, pollen, false);
    }

}
