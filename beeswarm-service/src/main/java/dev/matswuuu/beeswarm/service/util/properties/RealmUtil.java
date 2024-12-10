package dev.matswuuu.beeswarm.service.util.properties;

import lombok.experimental.UtilityClass;
import ru.cristalix.core.realm.RealmId;

@UtilityClass
public class RealmUtil {

    public static String getRealmName(RealmId realmId) {
        return "%s:%s".formatted(realmId.getRealmName(), realmId.getId());
    }

}
