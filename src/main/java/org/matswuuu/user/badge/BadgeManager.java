package org.matswuuu.user.badge;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeManager implements Listener {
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

    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val outData = new ModTransfer();
        for (val e : user.getBadges().entrySet()) {
            val name = e.getKey();
            val badge = badges.get(name);
            val badgeLevel = e.getValue();
            val levels = badge.levels();
            val requirement = badgeLevel.getRequirement();

            outData.writeString(name)
                    .writeString(badge.localizedName())
                    .writeString(requirement.first().name())
                    .writeString(badgeLevel.getRequirement().first().name())
                    .writeInt(levels.size());

            for (val level : levels) {
                val value = GsonUtility.getBuffsMap(level.getAsJsonObject().get("buff"))
                        .values().stream().toList().getFirst();

                outData.writeDouble(value);
            }
        }

        outData.send("bss:add_badge", player);
    }
}
