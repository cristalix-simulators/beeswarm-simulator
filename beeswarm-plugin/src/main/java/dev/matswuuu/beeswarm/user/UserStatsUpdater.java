package dev.matswuuu.beeswarm.user;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Statistic;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Scheduler(period = 30)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserStatsUpdater implements Runnable, Listener {

    Cache<UUID, LastData> cache = new CacheBuilder<>()
            .expireAfterWrite(1, TimeUnit.MINUTES)
            .build();
    GamePlayerService gamePlayerService;

    private void updatePlayTime(User user) {
        var player = user.getPlayer();
        if (player == null) return;

        var seconds = player.getStatistic(Statistic.PLAY_ONE_TICK) / 20D;
        if (seconds >= 1) {
            player.setStatistic(Statistic.PLAY_ONE_TICK, 0);
            var hours = 1D / 60 / 60;
            new UserCompleteTaskEvent(user, QuestRequirement.PLAYTIME, hours).callEvent();
        }
    }

    @Override
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var userStatName = user.getStatMap();

            user.getPlayer().setWalkSpeed(Math.min(1, userStatName.getValue(StatName.MOVE_SPEED)));

            updatePlayTime(user);

            var uuid = user.getId();
            var pollen = user.getPollen();
            var honey = user.getHoney();
            var capacity = userStatName.getValue(StatName.CAPACITY) * userStatName.getValue(StatName.CAPACITY_MULTIPLIER);

            var data = new LastData(pollen, honey, capacity);

            var oldData = cache.getIfPresent(uuid);
            if (oldData == null || !oldData.equals(data)) {
                cache.put(uuid, data);
                ModTransferManager.get().send(ModTransferChannel.OVERLAY_TOP_BAR_UPDATE, user,
                        honey, pollen, capacity
                );
            }
        }
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        cache.invalidate(event.getPlayer().getUniqueId());
    }

    private record LastData(double pollen, double honey, double capacity) {
    }

}
