package org.matswuuu.bear.other.brown;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.bear.BearManager;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.bear.quest.QuestManager;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.*;

import static org.matswuuu.bear.quest.Quest.Requirement.*;

@GsonDeserializer(clazz = BrownBear.class, files = {"brownBear"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class BrownBearManager implements InitializableManager, JsonDeserializer<BrownBear> {

    GsonManager gsonManager;
    FieldManager fieldManager;
    QuestManager questManager;
    BearManager bearManager;
    BeeManager beeManager;

    @NonFinal
    BrownBear bear;

    @Override
    public void initialize() {
        bear = gsonManager.getGson("bear/other/brown.json", BrownBear.class);
        val npc = bearManager.createNpc(bear);
        npc.setOnPlayerRightClick(this::npcClick);
    }

    private double getAmountRequired(int questsCompleted) {
        val min = 1_000;
        val max = 1_000_000_000_000L;

        return Math.floor(min + ((max - min) * Math.pow((double) questsCompleted / 800, 4)));
    }

    private Quest getQuest(User user) {
        val patternsList = bear.getPatterns().entrySet().stream().toList();
        val random = new Random();
        val pattern = patternsList.get(random.nextInt(patternsList.size()));

        val pair = user.getQuests().get(bear.getName());
        val questsCompleted = pair == null ? 1 : pair.getFirst();
        val rewards = bear.getRewards();

        val itemReward = new HashMap<String, Integer>(){{
            put("ticket", questsCompleted / 10 + 1);
            put("royal_jelly", questsCompleted / 5 + 1);
        }};
        if (questsCompleted % 3 == 0) itemReward.put("jelly_beans", 1);
        val itemPair = rewards.get(questsCompleted);
        if (itemPair != null) itemReward.put(itemPair.getFirst(), itemPair.getSecond());

        val allRequirements = new EnumMap<Quest. Requirement, Map<String, Double>>(Quest.Requirement.class){{
            put(COLLECT_ANY_POLLEN_FROM_FIELD, new HashMap<>());
        }};

        val amount = beeManager.countBees(user);
        val fieldsAmount = pattern.getKey();
        for (int i = 0; i < fieldsAmount; i++) {
            val field = fieldManager.getRandomField(amount);
            allRequirements.get(COLLECT_ANY_POLLEN_FROM_FIELD)
                    .put(field.getName(), getAmountRequired(questsCompleted));
        }

        val coloredPollenAmount = pattern.getValue();
        for (int i = 0; i < coloredPollenAmount; i++) {
            val color = Field.FlowerColor.VALUES[random.nextInt(Field.FlowerColor.VALUES.length - 1)];
            val requirementColorPollen = switch (color) {
                case RED -> COLLECT_RED_POLLEN;
                case BLUE -> COLLECT_BLUE_POLLEN;
                case WHITE -> COLLECT_WHITE_POLLEN;
                default -> throw new RuntimeException();
            };

            if (!allRequirements.containsKey(requirementColorPollen))
                allRequirements.put(requirementColorPollen, new HashMap<>());

            allRequirements.get(requirementColorPollen).put("", getAmountRequired(questsCompleted));
        }

        return new Quest(
                "brownQuest",
                "beeswarm.quest.brown.localizedname",
                allRequirements,
                "beeswarm.quest.brown.start",
                "beeswarm.quest.brown.during",
                "beeswarm.quest.brown.completion",
                0,
                itemReward
        );
    }

    private void npcClick(Player player) {
        User user = player.getBungeePlayer();
        val pair = user.getQuests().get(bear.getName());
        val quest = pair == null ? null : pair.getSecond();

        if ((quest == null) || (quest.getState() == Quest.State.FINISHED))
            questManager.startQuest(user, bear, getQuest(user));
        else if (quest.getState() == Quest.State.COMPLETED)
            questManager.endQuest(user, bear, quest);
        else
            questManager.showDuring(player, quest);
    }

    @Override
    public BrownBear deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();

        val rewards = new HashMap<Integer, Pair<String, Integer>>();
        for (val e : jsonObject.get("rewards").getAsJsonObject().entrySet()) {
            val obj = e.getValue().getAsJsonObject();
            rewards.put(Integer.parseInt(e.getKey()),
                    new Pair<>(obj.get("item").getAsString(), obj.get("amount").getAsInt()));
        }
        val patterns = new HashMap<Integer, Integer>();
        for (val j : jsonObject.get("patterns").getAsJsonArray()) {
            val obj = j.getAsJsonObject();
            patterns.put(obj.get("fields").getAsInt(), obj.get("coloredPollen").getAsInt());
        }

        return new BrownBear(name, localizedName, rewards, patterns);
    }
}
