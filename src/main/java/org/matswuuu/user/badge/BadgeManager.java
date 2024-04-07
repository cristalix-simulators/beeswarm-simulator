package org.matswuuu.user.badge;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.core.display.messages.Mod;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeManager implements Listener {
    Map<String, Badge> badges = new HashMap<>();
    ItemManager itemManager;

    @Inject
    public BadgeManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        List<Badge> gsonList = GsonUtility.getGsonList("user/badges.json");
        for (val g : gsonList)
            badges.put(g.name(), g);

        ModTransfer.registerChannel("bss:request_badges", this::updateBadges);
        ModTransfer.registerChannel("bss:reward_badge", this::reward);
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

    private void updateBadges(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();

        val outData = new ModTransfer();
        for (val e : user.getBadges().entrySet()) {
            val name = e.getKey();
            val level = e.getValue();
            if (badges.get(name).levels().size() == level.getType().ordinal())
                continue;

            outData.writeString(name)
                    .writeDouble(level.getCompleted().getSecond().getSecond());
        }

        outData.send("bss:open_badge_menu", player);
    }

    private void reward(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        val userBadges = user.getBadges();
        val name = data.readString();
        val currentLevel = userBadges.get(name);

        user.changeItemAmount(itemManager.getItem("ticket"), currentLevel.getTickets());

        val levels =  badges.get(name).levels();

        val currentIndex = currentLevel.getType().ordinal();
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
            new ModTransfer()
                    .writeString(name)
                    .send("bss:complete_badge", player);
        } else {
            val nextLevel = GsonUtility.getGson(levels.get(nextIndex), BadgeLevel.class);
            user.getBadges().put(name, nextLevel);

            addBadge(name, nextLevel).send("bss:next_badge", player);
        }
    }

    private ModTransfer addBadge(String name, BadgeLevel badgeLevel) {
        val outData = new ModTransfer();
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

    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val outData = new ModTransfer();
        for (val e : user.getBadges().entrySet())
            outData.getBuffer().writeBytes(addBadge(e.getKey(), e.getValue()).getBuffer());

        outData.send("bss:add_badges", player);
    }
}
