package org.matswuuu.user.badge;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.matswuuu.BeeSwarm;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.shop.Shop;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.Manager;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeManager {
    Map<String, Badge> badges = new HashMap<>();

    @Inject
    public BadgeManager() {
        List<Badge> gsonList = GsonUtility.getGsonList("user/badges.json");
        for (val g : gsonList)
            badges.put(g.name(), g);
    }

    public Map<String, BadgeLevel> createBadges() {
        val map = new HashMap<String, BadgeLevel>();
        for (val e : badges.entrySet()) {
            val name = e.getKey();
            val badge = e.getValue();

            val badgeLevel = GsonUtility.getGson(badge.levels().getFirst(), BadgeLevel.class);
            map.put(name, badgeLevel);
        }

        return map;
    }
}
