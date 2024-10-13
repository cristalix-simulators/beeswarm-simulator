package dev.matswuuu.beeswarm.util;

import lombok.experimental.UtilityClass;
import ru.cristalix.core.realm.RealmId;

@UtilityClass
public class RealmUtil {

    public static String getRealmName(RealmId realmId) {
        return realmId.getRealmName() + ":" + realmId.getId();
    }

}
