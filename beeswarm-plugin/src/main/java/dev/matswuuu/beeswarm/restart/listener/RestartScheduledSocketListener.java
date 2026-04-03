package dev.matswuuu.beeswarm.restart.listener;

import dev.matswuuu.beeswarm.BSS;
import dev.matswuuu.beeswarm.restart.RestartService;
import dev.matswuuu.beeswarm.restart.RestartScheduledPackage;
import dev.matswuuu.sprukkit.commons.socket.SocketListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RestartScheduledSocketListener
        implements SocketListener<RestartScheduledPackage> {

    RestartService restartService;

//    @Override
//    public String getNamespace() {
//        return BSS.NAMESPACE;
//    }

    @Override
    public void onReceived(RealmId realmId, RestartScheduledPackage packet) {
//        restartService.setScheduledRestart(packet);
    }

}
