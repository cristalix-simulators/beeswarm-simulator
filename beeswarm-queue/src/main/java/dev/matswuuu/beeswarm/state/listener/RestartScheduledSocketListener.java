package dev.matswuuu.beeswarm.state.listener;

import dev.matswuuu.beeswarm.BSS;
import dev.matswuuu.beeswarm.restart.RestartScheduledPackage;
import dev.matswuuu.beeswarm.state.StateService;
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

    StateService stateService;

    @Override
    public String getNamespace() {
        return BSS.NAMESPACE;
    }

    @Override
    public void onReceived(RealmId realmId, RestartScheduledPackage packet) {
        stateService.setRestartReason(packet.getReason());
    }

}
