package org.matswuuu.user.badge;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.*;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BadgeManager implements InitializableManager, JsonSerializer<Badge>, JsonDeserializer<Badge> {

    List<JsonObject> badgesCache = new ArrayList<>();
    List<String> indexes = new ArrayList<>();
    GsonManager gsonManager;
    UserRepository userRepository;
    ItemManager itemManager;

    @Override
    public void initialize() {
        for (val j : GsonUtility.readJsonArray("user/badges.json")) {
            val obj = j.getAsJsonObject();
            badgesCache.add(obj);
            indexes.add(obj.get("name").getAsString());
        }

        AdvancedModTransfer.registerUserChannel("bss:reward_badge", this::reward);
    }

    private Badge createBadge(JsonObject json, BadgeType type, double completed) {
        val name = json.get("name").getAsString();
        val localizedName = json.get("localizedName").getAsString();
        val requirementJson = json.get("requirement").getAsJsonObject();
        val requirement = Quest.Requirement.valueOf(requirementJson.get("name").getAsString());
        val requirementKey = requirementJson.get("key").getAsString();
        val requirementValues = GsonUtility.getGson(json.get("requirementValues"), double[].class);
        val buff = Stats.valueOf(json.get("buff").getAsString());
        val buffValues = GsonUtility.getGson(json.get("buffValues"), double[].class);

        val allRequirements = new EnumMap<Quest.Requirement,
                Map<String, Double>>(Quest.Requirement.class);
        allRequirements.put(requirement, new HashMap<>() {{
            put(requirementKey, requirementValues[type.ordinal()]);
        }});

        return new Badge(name, localizedName, allRequirements, type,
                requirementValues, buff, buffValues, completed);
    }

    private Badge nextBadge(Badge badge) {
        val currentType = badge.getType();
        val currentOrdinal = currentType.ordinal();

        if (currentOrdinal == BadgeType.VALUES.length - 1) {
            badge.setState(Quest.State.FINISHED);
            return badge;
        }

        val nextType = BadgeType.VALUES[currentOrdinal + 1];
        val json = gsonManager.getCacheJson(badge.getName()).getFirst();
        return createBadge(json, nextType, 0);
    }

    private void reward(User user, AdvancedModTransfer data) {
        val name = data.readString();
        val userBadges = user.getBadges();
        val badge = userBadges.get(name);
        if (badge.getState() != Quest.State.COMPLETED) return;

        log.info("{}({}) got reward for {}",
                user.getPlayer().getName(), user.getUuid(), badge.getName());

        val nextBadge = nextBadge(badge);
        userBadges.replace(name, nextBadge);

        val type = badge.getType();
        val ordinal = type.ordinal();
        val buff = badge.getBuff();
        val buffValues = badge.getBuffValues();

        if (ordinal > 0) userRepository.changeStats(user, buff, -buffValues[ordinal - 1]);

        userRepository.changeStats(user, buff, buffValues[ordinal]);
        userRepository.changeItemAmount(user, itemManager.getItem("ticket"), type.getTickets());
    }

    private List<Badge> sort(Collection<Badge> badges) {
        val sortedItems = new ArrayList<>(badges);
        val comparator = Comparator.comparing(o ->
                indexes.indexOf(((Badge) o).getName()));
        sortedItems.sort(comparator);

        return sortedItems;
    }

    public Map<String, Badge> createBadges() {
        val badges = new HashMap<String, Badge>();
        for (val j : badgesCache) {
            val badge = createBadge(j, BadgeType.CADET, 0);
            badges.put(badge.getName(), badge);
        }

        return badges;
    }

    public void complete(User user, Quest.Requirement requirement, Map<String, Double> map) {
        for (val v : user.getBadges().values())
            v.complete(requirement, map);
    }

    public void sendBadges(User user) {
        val outData = new AdvancedModTransfer();

        for (val badge : sort(user.getBadges().values()))
            outData.writeString(badge.getName())
                    .writeString(badge.getLocalizedName())
                    .writeInt(badge.getType().ordinal())
                    .writeDoubleArray(badge.getRequirementValues())
                    .writeString(badge.getBuff().getName())
                    .writeDoubleArray(badge.getBuffValues());

        outData.send("bss:add_badges", user);
        updateBadges(user);
    }

    public void updateBadges(User user) {
        val outData = new AdvancedModTransfer();

        for (val e : user.getBadges().entrySet()) {
            val badge = e.getValue();
            outData.writeString(badge.getName()).writeDouble(badge.getCompleted());
        }

        outData.send("bss:update_badges", user);
    }

    public JsonElement serialize(Badge badge, Type type,
                                 JsonSerializationContext context) {
        val jsonObject = new JsonObject();

        jsonObject.addProperty("name", badge.getName());
        jsonObject.addProperty("badgeType", badge.getType().toString());
        jsonObject.addProperty("completed", badge.getCompleted());

        return jsonObject;
    }

    public Badge deserialize(JsonElement json, Type type,
                             JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val badgeType = BadgeType.valueOf(jsonObject.get("badgeType").getAsString());
        val completed = jsonObject.get("completed").getAsDouble();

        for (val j : badgesCache) {
            val n = j.get("name").getAsString();
            if (name.equals(n)) return createBadge(j, badgeType, completed);
        }

        throw new RuntimeException("Couldn't find badge with name " + name);
    }

}
