package dev.matswuuu.beeswarm.user;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.BeeSwarmOpenStatService;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Statistic;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserStatsUpdater {

    private static final double MILLIS = TimeUnit.SECONDS.toMillis(1);

    Cache<UUID, LastData> cache = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.MINUTES)
            .build();
    GamePlayerService gamePlayerService;
    BeeSwarmOpenStatService openStatService;

    private void updatePlayTime(User user) {
        var player = user.getPlayer();
        if (player == null) return;

        var seconds = player.getStatistic(Statistic.PLAY_ONE_TICK) / 20D;
        if (seconds >= 1) {
            player.setStatistic(Statistic.PLAY_ONE_TICK, 0);
            var hours = 1D / 60 / 60;
            new UserCompleteTaskEvent(user, QuestRequirement.PLAYTIME, hours).callEvent();
            user.getLeaderboardData().merge(LeaderboardKey.PLAYTIME, MILLIS, Double::sum);
            openStatService.addStatistic(user.getId(), LeaderboardKey.PLAYTIME.name().toLowerCase(), user.getLeaderboardData().get(LeaderboardKey.PLAYTIME) / 1000);
        }

        new UserCompleteTaskEvent(user, QuestRequirement.LOG_IN, 1).callEvent();
    }

    @BukkitSync
    @Scheduled(fixedRate = 500)
    public void run() {
        for (var user : gamePlayerService.<User>getOnlineGamePlayers()) {
            var uuid = user.getId();
            var pollen = user.getPollen();
            var honey = user.getHoney();
            var capacity = user.getCapacity();

            var data = new LastData(pollen, honey, capacity);

            var oldData = cache.getIfPresent(uuid);
            if (oldData == null || !oldData.equals(data)) {
                cache.put(uuid, data);
                ModTransferManager.get().send(MessageChannel.OVERLAY_TOP_BAR_UPDATE, user,
                        honey, pollen, capacity
                );
            }

            user.getPlayer().setWalkSpeed(user.getWalkSpeed());
            updatePlayTime(user);
        }
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        cache.invalidate(event.getPlayer().getUniqueId());
    }

    private record LastData(double pollen, double honey, double capacity) {
    }

}
