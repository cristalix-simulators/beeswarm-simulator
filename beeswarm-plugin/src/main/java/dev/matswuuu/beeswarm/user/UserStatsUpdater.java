package dev.matswuuu.beeswarm.user;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Statistic;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Scheduler(period = 30)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserStatsUpdater implements Runnable, Listener {

    Cache<UUID, LastData> cache = new CacheBuilder<>()
            .expireAfterWrite(1, TimeUnit.MINUTES)
            .build();
    GamePlayerService gamePlayerService;

    private void addPotion(User user, Stats buff, PotionEffectType type) {
        var player = user.getPlayer();
        if (player == null) return;

        player.removePotionEffect(type);

        var value = user.getStats().get(buff).intValue();
        if (value == 0) return;
        value = Math.max(value / 3, 1);

        player.addPotionEffect(new PotionEffect(type, 1_000_000, value, false, false));
    }

    private void updatePlayTime(User user) {
        var player = user.getPlayer();
        if (player == null) return;

        user.setSecondsPlayed(user.getSecondsPlayed() + 1);
        var ticksPlayed = player.getStatistic(Statistic.PLAY_ONE_TICK);
        if (ticksPlayed / 20 / 60 / 60 >= 1) {
            player.setStatistic(Statistic.PLAY_ONE_TICK, 0);
            new UserCompleteTaskEvent(user, QuestRequirement.PLAYTIME, 1L).callEvent();
        }
    }

    @SuppressWarnings("ConstantConditions")
    @Override
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            addPotion(user, Stats.MOVE_SPEED, PotionEffectType.SPEED);
            addPotion(user, Stats.JUMP_POWER, PotionEffectType.JUMP);

            updatePlayTime(user);

            var uuid = user.getId();
            var pollen = user.getPollen();
            var honey = user.getHoney();
            var capacity = user.getCapacity();
            var data = new LastData(pollen, honey, capacity);

            if (!cache.asMap().containsKey(uuid) || !cache.getIfPresent(uuid).equals(data)) {
                cache.put(uuid, data);
                ModTransferManager.get().send("bss:update_overlay", user,
                        honey, pollen, capacity
                );
            }
        }
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        cache.invalidate(event.getPlayer().getUniqueId());
    }

    @Value
    private static class LastData {

        double pollen;
        double honey;
        long capacity;

    }

}
