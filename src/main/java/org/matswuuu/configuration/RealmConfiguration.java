package org.matswuuu.configuration;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;

@Component
@ConfigurationProperties(prefix = "realm")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RealmConfiguration {

    String status;
    String readableName;
    String groupName;
    int maxPlayers;

    @PostConstruct
    public void init() {
        var realmInfo = IRealmService.get().getCurrentRealmInfo();
        realmInfo.setStatus(RealmStatus.valueOf(status));
        realmInfo.setReadableName(readableName);
        realmInfo.setGroupName(groupName);
        realmInfo.setMaxPlayers(maxPlayers);
    }

}
