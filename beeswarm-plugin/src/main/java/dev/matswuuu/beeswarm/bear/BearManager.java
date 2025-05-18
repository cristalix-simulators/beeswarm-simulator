package dev.matswuuu.beeswarm.bear;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bear.quest.service.BearQuestManager;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.util.*;
import java.util.function.Consumer;

@DependsOn("wada")
@Service
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BearManager {

    Collection<AbstractBear> bears = new HashSet<>();
    GameWorldService gameWorldService;
    BearQuestManager questService;
    Wada wada;

    public AbstractBear getBearByQuest(String questName) {
        return bears.stream()
                .filter(bear -> bear.getQuestNames().contains(questName))
                .findFirst()
                .orElseThrow();
    }

    public QuestData getQuest(Bear bear, int index) {
        return null;
//        var quests = bear.getQuests();
//        return index >= quests.size() ?
//                null : QuestData.fromQuest(quests.get(index));
    }

    public QuestData getQuest(Bear bear, String name) {
        var index = bear.getQuests().stream()
                .map(BearQuest::name)
                .toList()
                .indexOf(name);

        return getQuest(bear, index + 1);
    }

}
