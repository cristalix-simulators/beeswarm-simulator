package dev.matswuuu.beeswarm.realm;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.realm.RealmData;
import dev.matswuuu.beeswarm.data.realm.RealmType;
import dev.matswuuu.beeswarm.realm.configuration.RealmSelectionMenuConfiguration;
import dev.matswuuu.beeswarm.realm.payload.RealmSelectionMenuOpenPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmStatus;

import java.util.ArrayList;
import java.util.Comparator;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RealmSelectionMenu {

    RealmSelectionMenuConfiguration configuration;
    MessageService messageService;
    IRealmService realmService;

    public void open(User gamePlayer) {
        var canSeePrivate = gamePlayer.getPlayer().hasPermission("beeswarm.realm.see-private");

        var realms = new ArrayList<RealmData>();
        for (var realmInfo : realmService.getRealmsOfType("BSS")) {
            if (realmInfo.getStatus() != RealmStatus.WAITING_FOR_PLAYERS) continue;

            var id = realmInfo.getRealmId().getId();
            var type = configuration.isPublic(id) ? RealmType.PUBLIC : RealmType.PRIVATE;
            if (type == RealmType.PRIVATE && !canSeePrivate) continue;

            var realmData = RealmData.builder()
                    .id(id)
                    .type(type)
                    .readableName(realmInfo.getReadableName())
                    .players(realmInfo.getCurrentPlayers())
                    .maxPlayers(realmInfo.getMaxPlayers())
                    .build();
            realms.add(realmData);
        }

        realms.sort(Comparator.comparingInt(RealmData::getId));
        var payload = new RealmSelectionMenuOpenPayload(realms);
        messageService.send(gamePlayer, MessageChannel.REALM_SELECTION_MENU_OPEN, payload);
    }

}
