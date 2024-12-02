package dev.matswuuu.beeswarm.realm;

import dev.matswuuu.beeswarm.event.RealmStartEvent;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.IRealmService;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RealmListener {

    Set<Integer> knownRealms = new HashSet<>();
    ApplicationEventPublisher eventPublisher;
    IRealmService realmService;

    @PostConstruct
    public void init() {
        realmService.update();
    }

    // check for new realms
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void tick() {
        for (var realmInfo : realmService.getRealmsOfType("BSS")) {
            var id = realmInfo.getRealmId().getId();
            if (!knownRealms.contains(id)) {
                knownRealms.add(id);
                eventPublisher.publishEvent(new RealmStartEvent(realmInfo));
            }
        }
    }

}
