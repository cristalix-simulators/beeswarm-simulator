package dev.matswuuu.beeswarm.bear;

import com.destroystokyo.paper.console.TerminalConsoleCommandSender;
import dev.matswuuu.beeswarm.quest.BearQuestService;
import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BearService {

    GameWorldService gameWorldService;
    UserDataService userDataService;
    BearQuestService questService;
    Wada wada;

    @NonFinal
    List<Bear> basicBears;

    @PostConstruct
    public void init() {
        for (var bear : basicBears)
            addBear(bear, p -> npcClick(p, bear));
    }

    public void addBear(AbstractBear bear, Consumer<Player> onClick) {
        var name = bear.getName();
        var npcModule = wada.getFlexibleNPCManager();
        var npc = npcModule.npcBuilder()
                .name(bear.getLocalizedName())
                .skinFromUrl(Utils.getPngStorageUrl("entity/bear/" + name))
                .location(gameWorldService.getUniquePointLocation(name).add(0.5, 0, 0.5))
                .build();
        npcModule.addNpc(npc);
        npc.setOnPlayerRightClick(onClick);
    }

    public BearQuestData getQuest(Bear bear, int index) {
        var quests = bear.getQuests();
        return index >= quests.size() ?
                null : new BearQuestData(quests.get(index));
    }

    public BearQuestData getQuest(Bear bear, String name) {
        var index = bear.getQuests().stream()
                .map(BearQuest::getName)
                .toList()
                .indexOf(name);

        return getQuest(bear, index + 1);
    }

    private void npcClick(Player player, Bear bear) {
        var user = userDataService.getUser(player);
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
