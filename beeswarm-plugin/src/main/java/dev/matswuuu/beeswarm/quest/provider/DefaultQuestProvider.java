package dev.matswuuu.beeswarm.quest.provider;

import com.google.common.collect.Sets;
import dev.matswuuu.beeswarm.quest.configuration.DefaultQuestGiver;
import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.quest.provider.requirement.QuestRequirementProvider;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Lazy)
public class DefaultQuestProvider implements QuestProvider<DefaultQuestGiver> {

    private static final int HARDNESS_FACTOR = 8;
    private static final int MAX_REQUIREMENTS = 8;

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

        var hardness = Math.max(1, completedQuests / HARDNESS_FACTOR);
        var questRequirements = questProperties.possibleRequirements();
        var totalRequirements = new HashMap<QuestRequirement, Map<String, Double>>();

        for (var requirementsProvider : requirementsProviders) {
            var handleRequirements = requirementsProvider.getHandleRequirements();
            if (Collections.disjoint(questRequirements, handleRequirements)) continue;
            var intersection = Sets.intersection(questRequirements, handleRequirements);

            var requirements = requirementsProvider.getRequirements(gamePlayer, hardness, intersection);
            if (totalRequirements.size() == MAX_REQUIREMENTS) break;
            if (totalRequirements.size() + requirements.size() >= MAX_REQUIREMENTS) break;
            totalRequirements.putAll(requirements);
        }

        return new QuestData(questKey, questProperties.reward(), totalRequirements);
    }

}
