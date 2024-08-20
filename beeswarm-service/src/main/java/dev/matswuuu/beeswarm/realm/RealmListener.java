package dev.matswuuu.beeswarm.realm;

import dev.matswuuu.beeswarm.event.RealmStartEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.realm.RealmService;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RealmListener {

    Set<Integer> knownRealms = new HashSet<>();
    ApplicationEventPublisher applicationEventPublisher;
    IRealmService realmService;

    // check for new realms
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void tick() {
        for (var realmInfo : realmService.getRealmsOfType("BSS")) {
            var id = realmInfo.getRealmId().getId();
            if (!knownRealms.contains(id)) {
                knownRealms.add(id);
                applicationEventPublisher.publishEvent(new RealmStartEvent(realmInfo));
            }
        }
    }

}
