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
import org.matswuuu.field.FieldService;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemService;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.badge.BadgeManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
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
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class QuestService {

    IDialogModule dialogModule = Wada.get().getDialogModule();
    UserRepository userRepository;
    ItemService itemService;
    FieldService fieldService;
    EnemyMobManager enemyMobManager;
    BadgeManager badgeManager;

    @Getter
    Quest endQuest = new Quest(
            "endQuest",
            "",
            new HashMap<>(),
            "",
            "",
            "",
            -1,
            new HashMap<>()
    );

    private String getLocalizationKey(String key) {
        var item = itemService.getItem(key);
        if (item != null) key = item.getLocalizedName();

        var field = fieldService.getField(key);
        if (field != null) key = field.getLocalizedName();

        var mobLocalizedName = enemyMobManager.getMobLocalizedName(key);
        if (mobLocalizedName != null) key = mobLocalizedName;

        return key.toLowerCase();
    }

    public void complete(User user, Quest.Requirement requirement, Map<String, Long> map) {
        for (var v : user.getQuests().values())
            v.getSecond().complete(requirement, map);
    }

    public void startQuest(User user, AbstractBear bear, Quest quest) {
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

        var allRequirements = quest.getAllRequirements();
        if (allRequirements.containsKey(Quest.Requirement.RAISE_BEE_LEVEL))
            completeRaiseBeeLevel(user);
        else if (allRequirements.containsKey(Quest.Requirement.DISCOVER_BEE_TYPE))
            completeDiscordBeeType(user);
    }

    private void completeRaiseBeeLevel(User user) {
        for (var bee : user.getBees().values()) {
            if (bee == null) continue;

            var level = bee.getLevel();
            for (int i = 2; i <= level; i++)
                complete(user, Quest.Requirement.RAISE_BEE_LEVEL, Map.of(String.valueOf(i), 1L));
        }
    }

    private void completeDiscordBeeType(User user) {
        var uniqueTypesAmount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .map(bee -> bee.getBeeType().getName())
                .collect(Collectors.toSet())
                .size();

        complete(user, Quest.Requirement.DISCOVER_BEE_TYPE, Map.of("", (long) uniqueTypesAmount));
    }

    public void endQuest(User user, AbstractBear bear, Quest quest) {
        complete(user, Quest.Requirement.COMPLETE_QUEST, Map.of("", 1L));
        badgeManager.complete(user, Quest.Requirement.COMPLETE_QUEST, Map.of("", 1L));

        log.info("{}({}) ended quest {}",
                user.getPlayer().getName(), user.getUuid(), quest.getName());

        userRepository.changeHoneyAmount(user, quest.getHoneyReward());
        for (var e : quest.getItemReward().entrySet())
            userRepository.changeItemAmount(user, itemService.getItem(e.getKey()), e.getValue());

        var pair = user.getQuests().get(bear.getName());
        pair.setFirst(pair.getFirst() + 1);

        dialogModule.dialogBuilder()
                .title(quest.getLocalizedName())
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
                .title(quest.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getDuring())
                .build()
                .send(player);
    }

    public void sendQuests(User user) {
        for (var pair : user.getQuests().values()) {
            var quest = pair.getSecond();
            if ((quest.getHoneyReward() == -1) || (quest.getState() == Quest.State.FINISHED)) continue;

            var outData = new AdvancedModTransfer()
                    .writeString(quest.getName())
                    .writeString(quest.getLocalizedName());

            for (var e : quest.getAllRequirements().entrySet()) {
                for (var e1 : e.getValue().entrySet()) {
                    var key = getLocalizationKey(e1.getKey());
                    var value = e1.getValue();
                    var formatted = Utils.formatNumber(value);
                    var args = key.isEmpty() ? new Object[]{formatted} : new Object[]{formatted, key};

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
        var outData = new AdvancedModTransfer();

        for (var pair : user.getQuests().values()) {
            var quest = pair.getSecond();
            if (quest.getHoneyReward() == -1) continue;

            var size = quest.getAllCompleted().values().stream()
                    .mapToInt(Map::size)
                    .sum();

            outData.writeString(quest.getName()).writeInt(size);

            for (var e : quest.getAllCompleted().entrySet()) {
                for (var e1 : e.getValue().entrySet()) {
                    var key = getLocalizationKey(e1.getKey());

                    outData.writeString(e.getKey().toString() + key)
                            .writeDouble(e1.getValue());
                }
            }
        }

        outData.send("bss:update_quests", user);
    }

    private JsonObject mapToJson(Map<Quest.Requirement, Map<String, Long>> map) {
        var jsonObject = new JsonObject();

        for (var e : map.entrySet()) {
            var obj = new JsonObject();
            jsonObject.add(e.getKey().toString(), obj);

            for (var e1 : e.getValue().entrySet())
                obj.addProperty(e1.getKey(), e1.getValue());
        }

        return jsonObject;
    }

    private Map<Quest.Requirement, Map<String, Long>> jsonToMap(JsonElement json) {
        var jsonObject = json.getAsJsonObject();
        var map = new EnumMap<Quest.Requirement, Map<String, Long>>(Quest.Requirement.class);

        for (var e : jsonObject.entrySet()) {
            Map<String, Long> m = GsonUtility.getGsonMap(e.getValue(),
                    new TypeToken<Map<String, Long>>(){}.getType());
            map.put(Quest.Requirement.valueOf(e.getKey()), m);
        }

        return map;
    }

}
