package dev.matswuuu.beeswarm.bear;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bear.quest.service.BearQuestManager;
import dev.matswuuu.beeswarm.bear.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.bear.quest.data.QuestState;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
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
@ConfigurationProperties("bear")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BearManager {

    Collection<AbstractBear> bears = new HashSet<>();
    GameWorldService gameWorldService;
    BearQuestManager questService;
    Wada wada;

    @NonFinal
    List<Bear> basicBears;

    @PostConstruct
    public void init() {
        for (var bear : basicBears)
            addBear(bear, p -> npcClick(p, bear));
    }

    public void addBear(AbstractBear bear, Consumer<Player> onClick) {
        bears.add(bear);

        var name = bear.getName();
        var npcModule = wada.getFlexibleNPCManager();
        var npc = npcModule.npcBuilder()
                .name(I18NPattern.BEAR_WORLD_LOCALIZED_NAME_PATTERN.formatted(name))
                .skinFromUrl(Utils.getPngStorageUrl("entity/bear/" + name))
                .location(gameWorldService.getUniquePointLocation(name).add(0.5, 0, 0.5))
                .build();
        npcModule.addNpc(npc);
        npc.setOnPlayerRightClick(onClick);
    }

    public AbstractBear getBearByQuest(String questName) {
        return bears.stream()
                .filter(bear -> bear.getQuestNames().contains(questName))
                .findFirst()
                .orElseThrow();
    }

    public BearQuestData getQuest(Bear bear, int index) {
        var quests = bear.getQuests();
        return index >= quests.size() ?
                null : BearQuestData.fromQuest(quests.get(index));
    }

    public BearQuestData getQuest(Bear bear, String name) {
        var index = bear.getQuests().stream()
                .map(BearQuest::name)
                .toList()
                .indexOf(name);

        return getQuest(bear, index + 1);
    }

    private void npcClick(Player player, Bear bear) {
        var user = GamePlayerUtil.getGamePlayer(player);
        var quest = user.getQuests().getCurrentQuest(bear.getName());

        if (quest == null)
            questService.startQuest(user, bear, getQuest(bear, 0));
        else if (quest.getState() == QuestState.FINISHED)
            questService.startQuest(user, bear, getQuest(bear, quest.getName()));
        else if (quest.getState() == QuestState.COMPLETED)
            questService.endQuest(user, bear, quest);
        else
            questService.showDuring(player, quest);
    }

}
