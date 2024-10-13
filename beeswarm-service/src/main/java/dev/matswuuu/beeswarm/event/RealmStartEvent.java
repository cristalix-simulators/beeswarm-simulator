package dev.matswuuu.beeswarm.event;

import org.springframework.context.ApplicationEvent;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.realm.RealmInfo;

public class RealmStartEvent extends ApplicationEvent {

    public RealmStartEvent(Object source) {
        super(source);
    }

    public RealmId getRealmId() {
        return ((RealmInfo) source).getRealmId();
    }

}
