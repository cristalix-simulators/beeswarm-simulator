package org.matswuuu.bear.quest;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.bear.AbstractBear;
import org.matswuuu.field.FieldManager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.badge.BadgeManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.dialog.IDialogModule;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class QuestManager implements Manager, JsonSerializer<Quest>, JsonDeserializer<Quest> {

    IDialogModule dialogModule = Wada.get().getDialogModule();
    UserRepository userRepository;
    ItemManager itemManager;
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;
    BadgeManager badgeManager;

    @Getter
    Quest endQuest = new Quest(
            "endQuest",
            "beeswarm.quest.endquest.localizedname",
            new HashMap<>(),
            "beeswarm.quest.endquest.start",
            "beeswarm.quest.endquest.during",
            "beeswarm.quest.endquest.completion",
            0,
            new HashMap<>()
    );

    private String getLocalizationKey(String key) {
        val item = itemManager.getItem(key);
        if (item != null) key = item.getLocalizedName();

        val field = fieldManager.getField(key);
        if (field != null) key = field.getLocalizedName();

        val mobLocalizedName = enemyMobManager.getMobLocalizedName(key);
        if (mobLocalizedName != null) key = mobLocalizedName;

        return key.toLowerCase();
    }

    public void complete(User user, Quest.Requirement requirement, Map<String, Double> map) {
        for (val v : user.getQuests().values())
            v.getSecond().complete(requirement, map);
    }

    public void startQuest(User user, AbstractBear bear, Quest quest) {
        if (quest == endQuest) return;

        log.info("{}({}) started new quest {}",
                user.getPlayer().getName(), user.getUuid(), quest.getName());

        dialogModule.dialogBuilder()
                .title(quest.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getStart())
                .build()
                .send(user.getPlayer());

        user.getQuests().compute(bear.getName(), (_, previousPair) ->
                new Pair<>(previousPair == null ? 0 : previousPair.getFirst(), quest));

        val allRequirements = quest.getAllRequirements();
        if (allRequirements.containsKey(Quest.Requirement.RAISE_BEE_LEVEL)) {
            for (val bee : user.getBees().values()) {
                if (bee == null) continue;

                val level = bee.getLevel();
                for (int i = 2; i <= level; i++)
                    complete(user, Quest.Requirement.RAISE_BEE_LEVEL, Map.of(String.valueOf(i), 1.0));
            }
        } else if (allRequirements.containsKey(Quest.Requirement.DISCOVER_BEE_TYPE)) {
            val uniqueTypesAmount = user.getBees().values().stream()
                    .filter(Objects::nonNull)
                    .map(Bee::getName)
                    .collect(Collectors.toSet())
                    .size();

            complete(user, Quest.Requirement.DISCOVER_BEE_TYPE, Map.of("", (double) uniqueTypesAmount));
        }
    }

    public void endQuest(User user, AbstractBear bear, Quest quest) {
        complete(user, Quest.Requirement.COMPLETE_QUEST, Map.of("", 1d));
        badgeManager.complete(user, Quest.Requirement.COMPLETE_QUEST, Map.of("", 1d));

        log.info("{}({}) ended quest {}",
                user.getPlayer().getName(), user.getUuid(), quest.getName());

        userRepository.changeHoneyAmount(user, quest.getHoneyReward());
        for (val e : quest.getItemReward().entrySet())
            userRepository.changeItemAmount(user, itemManager.getItem(e.getKey()), e.getValue());

        val name = quest.getName();

        val pair = user.getQuests().get(bear.getName());
        pair.setFirst(pair.getFirst() + 1);

        dialogModule.dialogBuilder()
                .title(name)
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getCompletion())
                .build()
                .send(user.getPlayer());

        quest.setState(Quest.State.FINISHED);

        new AdvancedModTransfer()
                .writeString(quest.getName())
                .send("bss:remove_quest", user);
    }

    public void showDuring(Player player, Quest quest) {
        dialogModule.dialogBuilder()
                .title(quest.getName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getDuring())
                .build()
                .send(player);
    }

    public void sendQuests(User user) {
        for (val pair : user.getQuests().values()) {
            val quest = pair.getSecond();
            if (quest == endQuest) return;

            val outData = new AdvancedModTransfer()
                    .writeString(quest.getName())
                    .writeString(quest.getLocalizedName());

            for (val e : quest.getAllRequirements().entrySet()) {
                for (val e1 : e.getValue().entrySet()) {
                    val key = getLocalizationKey(e1.getKey());
                    val value = e1.getValue();
                    val formatted = Utils.formatNumber(value);
                    val args = key.isEmpty() ? new Object[]{formatted} : new Object[]{formatted, key};

                    outData.writeString(I18n.of(e.getKey().getTemplate(), args))
                            .writeString(e.getKey().toString() + key)
                            .writeDouble(value);
                }
            }

            outData.send("bss:add_quest", user);
        }

        updateQuests(user);
    }

    public void updateQuests(User user) {
        val outData = new AdvancedModTransfer();

        for (val pair : user.getQuests().values()) {
            val quest = pair.getSecond();
            if (quest == endQuest) continue;

            val size = quest.getAllCompleted().values().stream()
                    .mapToInt(Map::size)
                    .sum();

            outData.writeString(quest.getName()).writeInt(size);

            for (val e : quest.getAllCompleted().entrySet()) {
                for (val e1 : e.getValue().entrySet()) {
                    val key = getLocalizationKey(e1.getKey());

                    outData.writeString(e.getKey().toString() + key)
                            .writeDouble(e1.getValue());
                }
            }
        }

        outData.send("bss:update_quests", user);
    }

    private JsonObject mapToJson(Map<Quest.Requirement, Map<String, Double>> map) {
        val jsonObject = new JsonObject();

        for (val e : map.entrySet()) {
            val obj = new JsonObject();
            jsonObject.add(e.getKey().toString(), obj);

            for (val e1 : e.getValue().entrySet())
                obj.addProperty(e1.getKey(), e1.getValue());
        }

        return jsonObject;
    }

    private Map<Quest.Requirement, Map<String, Double>> jsonToMap(JsonElement json) {
        val jsonObject = json.getAsJsonObject();
        val map = new EnumMap<Quest.Requirement, Map<String, Double>>(Quest.Requirement.class);

        for (val e : jsonObject.entrySet()) {
            Map<String, Double> m = GsonUtility.getGsonMap(e.getValue(),
                    new TypeToken<Map<String, Double>>(){}.getType());
            map.put(Quest.Requirement.valueOf(e.getKey()), m);
        }

        return map;
    }

    @Override
    public JsonElement serialize(Quest quest, Type type,
                                 JsonSerializationContext context) {
        val jsonObject = new JsonObject();

        jsonObject.addProperty("name", quest.getName());
        jsonObject.addProperty("localizedName", quest.getLocalizedName());
        jsonObject.addProperty("start", quest.getStart());
        jsonObject.addProperty("during", quest.getDuring());
        jsonObject.addProperty("completion", quest.getCompletion());
        jsonObject.addProperty("honeyReward", quest.getHoneyReward());
        jsonObject.add("itemReward", GsonUtility.fromItemMap(quest.getItemReward()));
        jsonObject.add("requirements", mapToJson(quest.getAllRequirements()));
        jsonObject.add("completed", mapToJson(quest.getAllCompleted()));

        return jsonObject;
    }

    @Override
    public Quest deserialize(JsonElement json, Type type,
                             JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val start = jsonObject.get("start").getAsString();
        val during = jsonObject.get("during").getAsString();
        val completion = jsonObject.get("completion").getAsString();
        val honeyReward = jsonObject.get("honeyReward").getAsLong();
        val itemReward = GsonUtility.getItemMap(jsonObject.get("itemReward"));
        val allRequirements = jsonToMap(jsonObject.get("requirements"));

        if (jsonObject.has("completed")) {
            val allCompleted = jsonToMap(jsonObject.get("completed"));

            return new Quest(name, localizedName, allRequirements, allCompleted, start,
                    during, completion, honeyReward, itemReward);
        }

        return new Quest(name, localizedName, allRequirements, start, during,
                completion, honeyReward, itemReward);
    }

}
