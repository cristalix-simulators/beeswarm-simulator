package dev.matswuuu.beeswarm.restart;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.restart.message.RestartMessage;
import dev.matswuuu.beeswarm.util.Topics;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RestartService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    KafkaTemplate<String, Object> kafkaTemplate;
    Wada wada;

    @NonFinal
    RestartMessage scheduledRestart;

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    public void notifyPlayers() {
        var untilRestart = getUntilRestart();
        if (untilRestart == -1) return;

        if (untilRestart <= 0) {
            Bukkit.shutdown();
        } else if (untilRestart < TimeUnit.SECONDS.toMillis(30)) {
            MessageUtil.sendAll(I18N.BEESWARM_NOTIFICATION_RESTART_LEFT_UNTIL, (int) (untilRestart / 1_000));
        }
    }

    public void scheduleRestart(String reason, Duration time) {
        reason = reason == null || reason.isEmpty() ? "*" : reason;
        scheduledRestart = new RestartMessage(reason, System.currentTimeMillis() + time.toMillis());
        kafkaTemplate.send(Topics.RESTART, scheduledRestart);
    }

    public long getUntilRestart() {
        return scheduledRestart == null ?
                -1 : scheduledRestart.restartTime() - System.currentTimeMillis();
    }

    public void setScheduledRestart(RestartMessage restartMessage) {
        scheduledRestart = restartMessage;
        sendPopUp(Bukkit.getOnlinePlayers());
    }

    public void sendPopUp(Collection<? extends Player> players) {
        var restartMillis = scheduledRestart.restartTime();
        var instant = Instant.ofEpochMilli(restartMillis);
        var moscowZone = ZoneId.of("Europe/Moscow");
        var restartTime = TIME_FORMATTER.format(instant.atZone(moscowZone));
        var text = I18n.of(I18N.BEESWARM_ALERT_RESTART_RESTART_SCHEDULED, restartTime, scheduledRestart.reason());
        wada.getAlertManager().sendPopUpMessage(players, text, restartMillis / 1_000D);

        for (var player : players) {
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 2, 0);
        }
    }

}
