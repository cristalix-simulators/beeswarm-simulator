package org.matswuuu.user.badge;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.matswuuu.BeeSwarm;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeManager {
    Map<String, Badge> badges = new HashMap<>();

    @Inject
    public BadgeManager() {
        GsonUtility.loadCacheJson("user/badges.json");
    }
}
