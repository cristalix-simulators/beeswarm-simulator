package org.matswuuu.user.badge;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.bear.Quest;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.AdvancedModTransfer;

import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class BadgeManager implements InitializableManager {

    ItemManager itemManager;

    @Override
    public void initialize() {
        GsonUtility.loadCacheJson("user/badges.json", Badge.class);

        AdvancedModTransfer.registerUserChannel("bss:request_badges", this::updateBadges);
//        AdvancedModTransfer.registerUserChannel("bss:reward_badge", this::reward);
    }

    private Badge createBadge(JsonObject json, BadgeType type) {
        val name = json.get("name").getAsString();
        val localizedName = json.get("localizedName").getAsString();
        val buffName = Stats.valueOf(json.get("buff").getAsString());
        val buffValues = GsonUtility.getGson(json.get("buffValues"), double[].class);
        val requirementJson = json.get("requirement").getAsJsonObject();
        val requirement = Quest.Requirement.valueOf(requirementJson.get("name").getAsString());
        val requirementKey = requirementJson.get("key").getAsString();
        val requirementValues = GsonUtility.getGson(json.get("requirementValues"), double[].class);

        val ordinal = type.ordinal();

        val allRequirements = new EnumMap<Quest.Requirement,
                Map<String, Double>>(Quest.Requirement.class);
        val requirementMap = new HashMap<String, Double>(){{
            put(requirementKey, requirementValues[ordinal]);
        }};
        allRequirements.put(requirement, requirementMap);

        val buff = new EnumMap<Stats, Double>(Stats.class){{
            put(buffName, buffValues[ordinal]);
        }};

        return new Badge(name, localizedName, allRequirements, type, buff);
    }

    private Badge nextBadge(Badge badge) {
        val currentType = badge.getType();
        val currentOrdinal = currentType.ordinal();

        if (currentOrdinal == BadgeType.VALUES.length - 1) {
            badge.setState(Quest.State.FINISHED);
            return badge;
        }

        val nextType = BadgeType.VALUES[currentOrdinal + 1];
        val json = GsonUtility.getCacheJson(badge.getName()).getFirst();
        return createBadge(json, nextType);
    }

    public void createAllBadges(User user) {
        val badgesCache = GsonUtility.getJsonCache().values().stream()
                .filter(p -> p.getSecond() == Badge.class)
                .toList();

        val userBadges = user.getBadges();
        for (val pair : badgesCache) {
            val badge = createBadge(pair.getFirst(), BadgeType.CADET);
            userBadges.put(badge.getName(), badge);
        }
    }

    public void completeBadges(User user, Quest.Requirement requirement, Map<String, Double> map) {
        val userBadges = user.getBadges();

        for (val e : userBadges.entrySet()) {
            val badge = e.getValue();
            badge.complete(requirement, map);

            if (badge.getState() == Quest.State.COMPLETED) {
                val nextBadge = nextBadge(badge);
                userBadges.replace(e.getKey(), nextBadge);
            }
        }
    }

    private void updateBadges(User user, AdvancedModTransfer transfer) {
        val userBadges = user.getBadges();

        val outData = new AdvancedModTransfer();
        for (val e : userBadges.entrySet()) {
            val badge = e.getValue();
            outData.writeDouble(badge.getc)
        }
    }

    @EventHandler
    private void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val outData = new AdvancedModTransfer();
        for (val badge : user.getBadges().values()) {
            val buffer = badge.getData().getBuffer();
            outData.getBuffer().writeBytes(buffer);

            for (val k : badge.getBuff().keySet())
                outData.writeString(k.getName());

            val jsonBadge = GsonUtility.getCacheJson(badge.getName()).getFirst();
            val buffValues = GsonUtility.getGson(jsonBadge.get("buffValues"), double[].class);

            outData.writeDoubleArray(buffValues).writeInt(badge.getType().ordinal());
        }

        outData.send("bss:add_badges");
    }

}
