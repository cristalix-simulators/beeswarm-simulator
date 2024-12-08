package dev.matswuuu.beeswarm.queue;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TestRe {

    IRealmService realmService;

    @PostConstruct
    public void a() {
        var info = realmService.getCurrentRealmInfo();
        info.setGroupName("BeeSwarm");
        info.setReadableName("BeeSwarm лобби");
        info.setServicedServers(new String[]{"BSS"});
        info.setStatus(RealmStatus.WAITING_FOR_PLAYERS);
        info.setMaxPlayers(500);
        info.setLobbyServer(true);
        info.setExtraSlots(15);
    }

}
