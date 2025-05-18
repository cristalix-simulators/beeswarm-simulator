package dev.matswuuu.beeswarm.quest.provider;

import dev.matswuuu.beeswarm.quest.configuration.DefaultQuestGiver;
import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.provider.requirement.QuestRequirementProvider;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DefaultQuestProvider implements QuestProvider<DefaultQuestGiver> {

    private static final int HARDNESS_FACTOR = 8;

    Set<QuestRequirementProvider> requirementsProviders;

    @Override
    public Class<? extends QuestGiver> getHandleClass() {
        return DefaultQuestGiver.class;
    }

    @Override
    public QuestData getQuestData(User gamePlayer, DefaultQuestGiver questGiver) {
        var questKey = questGiver.getQuestKey();
        var completedQuests = gamePlayer.getQuests().getCompletedQuestsAmount(questKey);
        var questProperties = questGiver.getQuests().floorEntry(completedQuests).getValue();

        var hardness = completedQuests / HARDNESS_FACTOR;
        var questRequirements = new ArrayList<>(questProperties.possibleRequirements());
        Collections.shuffle(questRequirements);
        var totalRequirements = new HashMap<QuestRequirement, Map<String, Long>>();

        for (var requirementsProvider : requirementsProviders) {
            var handleRequirements = requirementsProvider.getHandleRequirements();
            if (!Collections.disjoint(questRequirements, handleRequirements)) continue;

            var requirements = requirementsProvider.getRequirements(gamePlayer, hardness, questRequirements);
            if (totalRequirements.size() == 8) break;
            if (totalRequirements.size() + requirements.size() >= 8) break;
            totalRequirements.putAll(requirements);
        }

        return new QuestData(questKey, questProperties.reward(), totalRequirements);
    }

}
