package org.matswuuu.user.badge;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.UserModTransfer;
import ru.cristalix.core.i18n.I18n;

import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class BadgeManager implements InitializableManager {

    Map<String, Badge> badges = new HashMap<>();
    ItemManager itemManager;

    @Override
    public void initialize() {
        List<Badge> gsonList = GsonUtility.getGsonList("user/badges.json");
        for (val g : gsonList)
            badges.put(g.name(), g);

        UserModTransfer.registerUserChannel("bss:request_badges", this::updateBadges);
        UserModTransfer.registerUserChannel("bss:reward_badge", this::reward);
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

    private void updateBadges(User user, UserModTransfer data) {
        val outData = new UserModTransfer();
        for (val e : user.getBadges().entrySet()) {
            val name = e.getKey();
            val level = e.getValue();

            if (badges.get(name).levels().size() == level.getType().ordinal()) continue;

            outData.writeString(name)
                    .writeDouble(level.getCompleted().getSecond().getSecond());
        }

        outData.send("bss:open_badge_menu", user);
    }

    private void reward(User user, UserModTransfer data) {
        val userBadges = user.getBadges();
        val name = data.readString();
        val currentLevel = userBadges.get(name);
        val badgeType = currentLevel.getType();

        user.changeItemAmount(itemManager.getItem("ticket"), badgeType.getTickets());

        val levels =  badges.get(name).levels();

        val currentIndex = badgeType.ordinal();
        if (currentIndex != 0) {
            val previousLevel = levels.get(currentIndex - 1);

            val buff = GsonUtility.getBuffsMap(previousLevel.getAsJsonObject().get("buff"));
            for (val e : buff.entrySet())
                user.changeStats(e.getKey(), -e.getValue());
        }

        for (val e : currentLevel.getBuff().entrySet())
            user.changeStats(e.getKey(), e.getValue());

        val nextIndex = currentIndex + 1;
        if (nextIndex == levels.size()) {
            new UserModTransfer()
                    .writeString(name)
                    .send("bss:complete_badge", user);
        } else {
            val nextLevel = GsonUtility.getGson(levels.get(nextIndex), BadgeLevel.class);
            user.getBadges().put(name, nextLevel);

            addBadge(name, nextLevel).send("bss:next_badge", user);
        }
    }

    private UserModTransfer addBadge(String name, BadgeLevel badgeLevel) {
        val outData = new UserModTransfer();
        val badge = badges.get(name);

        val levels = badge.levels();
        val pair = badgeLevel.getRequirement().getSecond();
        val value = pair.getSecond();
        val key = pair.getFirst();
        val requirementType = badgeLevel.getRequirement().getFirst();

        val args = key.isEmpty() ? new Object[]{value} : new Object[]{key, value};

        outData.writeString(name)
                .writeString(badge.localizedName())
                .writeString(I18n.of(requirementType.getTemplate(), args))
                .writeDouble(value)
                .writeDouble(badgeLevel.getCompleted().getSecond().getSecond())
                .writeInt(levels.size())
                .writeInt(badgeLevel.getType().ordinal());

        for (val level : levels) {
            val v = GsonUtility.getBuffsMap(level.getAsJsonObject().get("buff"))
                    .values().stream().toList().getFirst();

            outData.writeDouble(v);
        }

        return outData;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val outData = new UserModTransfer();
        for (val e : user.getBadges().entrySet())
            outData.getBuffer().writeBytes(addBadge(e.getKey(), e.getValue()).getBuffer());

        outData.send("bss:add_badges", user);
    }
}
