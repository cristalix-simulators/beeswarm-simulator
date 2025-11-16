package dev.matswuuu.beeswarm.state;

import dev.matswuuu.sprukkit.queue.configuration.queue.QueueProperties;
import dev.matswuuu.sprukkit.queue.data.QueueData;
import dev.matswuuu.sprukkit.queue.service.queue.QueueServiceImpl;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;

import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class StateService {

    IRealmService realmService;
    QueueProperties queueProperties;

    @NonFinal
    String restartReason;

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    public void discoverRealms() {
        if (restartReason == null) return;

        var available = realmService.getRealmsOfType(queueProperties.getRealmType()).stream()
                .filter(realmInfo -> realmInfo.getStatus() == RealmStatus.WAITING_FOR_PLAYERS)
                .anyMatch(realmInfo -> queueProperties.getGroupName().equals(realmInfo.getGroupName()));
        if (available) {
            restartReason = null;
        }
    }

    public String getTitle() {
        return restartReason == null ?
                queueProperties.getTitle() : "Рестарт: %s".formatted(restartReason);
    }

}
