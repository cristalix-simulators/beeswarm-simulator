package dev.matswuuu.beeswarm.bear.other.brown;

import dev.matswuuu.beeswarm.bear.BearManager;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.quest.BearQuestManager;
import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.beeswarm.utils.UserUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Component
@ConfigurationProperties("bear.brown")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BrownBearManager {

    FieldService fieldService;
    BearQuestManager bearQuestManager;
    BearManager bearManager;

    @NonFinal
    BrownBear bear;

    @PostConstruct
    public void init() {
        bearManager.addBear(bear, this::npcClick);
    }

    private long getAmountRequired(int questsCompleted) {
        var min = 1_000;
        var max = 1_000_000_000_000L;

        return (long) Math.floor(min + ((max - min) * Math.pow(questsCompleted / 800d, 4)));
    }

    private BearQuestData getQuest(User user) {
        var patternsList = bear.getPatterns();
        var random = new Random();
        var pattern = patternsList.get(random.nextInt(patternsList.size()));

        var quests = user.getQuests();
        var questsCompleted = quests.getCompletedQuestsAmount(bear.getName());
        var rewards = bear.getRewards();

        var itemReward = new HashMap<String, Long>(){{
            put(ItemName.TICKET, questsCompleted / 10 + 1L);
            put(ItemName.ROYAL_JELLY, questsCompleted / 5 + 1L);
        }};
        if (questsCompleted % 3 == 0) itemReward.put(ItemName.JELLYBEANS, 1L);
        var itemPair = rewards.get(questsCompleted);
        if (itemPair != null) itemReward.put(itemPair.getKey(), itemPair.getValue());

        var requirements = new EnumMap<QuestRequirement, Map<String, Long>>(QuestRequirement.class){{
            put(QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, new HashMap<>());
        }};

        var amount = ObjectUtils.countNotNull(user.getBees());
        var fieldsAmount = pattern.getFields();
        for (int i = 0; i < fieldsAmount; i++) {
            var field = fieldService.getRandomField(Field.FieldColor.ANY, amount);
            requirements.get(QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD)
                    .put(field.getName(), getAmountRequired(questsCompleted));
        }

        var coloredPollenAmount = pattern.getColoredPollen();
        for (int i = 0; i < coloredPollenAmount; i++) {
            var color = Field.FlowerColor.VALUES[random.nextInt(Field.FlowerColor.VALUES.length - 1)];
            var requirementColorPollen = switch (color) {
                case RED -> QuestRequirement.COLLECT_RED_POLLEN;
                case BLUE -> QuestRequirement.COLLECT_BLUE_POLLEN;
                default -> QuestRequirement.COLLECT_WHITE_POLLEN;
            };

            if (!requirements.containsKey(requirementColorPollen))
                requirements.put(requirementColorPollen, new HashMap<>());

            requirements.get(requirementColorPollen).put(QuestRequirement.EMPTY_KEY, getAmountRequired(questsCompleted));
        }

        return new BearQuestData(
                "brownQuest",
                "beeswarm.quest.brown.localizedname",
                "beeswarm.quest.brown.start",
                "beeswarm.quest.brown.during",
                "beeswarm.quest.brown.completion",
                0,
                itemReward,
                requirements,
                new HashMap<>()
        );
    }

    private void npcClick(Player player) {
        var user = UserUtil.getUser(player);
        var quest = user.getQuests().getCurrentQuest(bear.getName());

        if ((quest == null) || (quest.getState() == QuestState.FINISHED))
            bearQuestManager.startQuest(user, bear, getQuest(user));
        else if (quest.getState() == QuestState.COMPLETED)
            bearQuestManager.endQuest(user, bear, quest);
        else
            bearQuestManager.showDuring(player, quest);
    }

}
