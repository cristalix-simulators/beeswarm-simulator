package dev.matswuuu.beeswarm.restart;

import dev.matswuuu.beeswarm.BSS;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.restart.event.PreRestartEvent;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.queue.configuration.queue.QueueProperties;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.alert.data.PopUpMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;
import ru.cristalix.core.transfer.ITransferService;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RestartService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    ISocketClient socketClient;
    ITransferService transferService;
    IRealmService realmService;
    QueueProperties queueProperties;
    SchedulerService schedulerService;

    Wada wada;

    @NonFinal
    RestartScheduledPackage scheduledRestart;

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    public void notifyPlayers() {
        var untilRestart = getUntilRestart();
        if (untilRestart == -1) return;

        if (untilRestart <= 0) {
            realmService.getCurrentRealmInfo().setStatus(RealmStatus.RESTARTING);
            transferToQueue();
        } else if (untilRestart < TimeUnit.SECONDS.toMillis(30)) {
            MessageUtil.sendAll(I18N.BEESWARM_NOTIFICATION_RESTART_LEFT_UNTIL, (int) (untilRestart / 1_000));
        }
    }

    private void transferToQueue() {
        var queueRealmId = queueProperties.getRealmId();
        if (queueRealmId == null) {
            log.warn("Queue realm is not set");
            Bukkit.shutdown();
            return;
        }

        new PreRestartEvent().callEvent();

        var players = Bukkit.getOnlinePlayers();
        var ids = players.stream()
                .map(Entity::getUniqueId)
                .toList();
        var playerMetadata = players.stream()
                .collect(Collectors.toMap(Entity::getUniqueId, PlayerUtil::getProfileProperties));
        transferService.transferBatch(ids, queueRealmId, Map.of(), playerMetadata);
        schedulerService.runTaskLater(Bukkit::shutdown, TimeUnit.MINUTES.toSeconds(1) * 20);
    }

    public void scheduleRestart(String reason, Duration time) {
        reason = reason == null || reason.isEmpty() ? "*" : reason;
        scheduledRestart = new RestartScheduledPackage(reason, System.currentTimeMillis() + time.toMillis());
//        socketClient.write(BSS.NAMESPACE, scheduledRestart);
        socketClient.write(scheduledRestart);
    }

    public long getUntilRestart() {
        return scheduledRestart == null ?
                -1 : scheduledRestart.getRestartTime() - System.currentTimeMillis();
    }

    public void setScheduledRestart(RestartScheduledPackage restartPackage) {
        scheduledRestart = restartPackage;
        sendPopUp(Bukkit.getOnlinePlayers());
    }

    public void sendPopUp(Collection<? extends Player> players) {
        var restartMillis = scheduledRestart.getRestartTime();
        var instant = Instant.ofEpochMilli(restartMillis);
        var moscowZone = ZoneId.of("Europe/Moscow");
        var restartTime = TIME_FORMATTER.format(instant.atZone(moscowZone));
        var text = I18n.of(I18N.BEESWARM_ALERT_RESTART_RESTART_SCHEDULED, restartTime, scheduledRestart.getReason());
        var message = PopUpMessage.builder()
                .message(text)
                .duration(restartMillis / 1_000D)
                .build();
        wada.getAlertManager().sendPopUpMessage(message, players);

        for (var player : players) {
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 2, 0);
        }
    }

}
