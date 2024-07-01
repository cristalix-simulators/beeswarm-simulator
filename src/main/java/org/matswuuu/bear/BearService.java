package org.matswuuu.bear;

import dev.matswuuu.game.world.GameWorldService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.matswuuu.quest.data.BearQuestData;
import org.matswuuu.quest.BearQuestService;
import org.matswuuu.quest.data.QuestState;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.UserService;
import org.matswuuu.user.test.UserDataService;
import org.matswuuu.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.Environment;
import org.springframework.core.env.PropertySource;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.flexiblenpc.IFlexibleNPC;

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

    @NonFinal
    List<Bear> basicBears;

    @PostConstruct
    public void init() {
        for (var bear : basicBears)
            addBear(bear, p -> npcClick(p, bear));
    }

    public void addBear(AbstractBear bear, Consumer<Player> onClick) {
        var npc = createNpc(bear);
        npc.setOnPlayerRightClick(onClick);
    }

    public IFlexibleNPC createNpc(AbstractBear bear) {
        var name = bear.getName();
        var npcModule = Wada.get().getFlexibleNPCManager();
        var npc = npcModule.npcBuilder()
                .name(bear.getLocalizedName())
                .skinFromUrl(Utils.getPngStorageUrl("entity/bear/" + name))
                .location(gameWorldService.getUniquePointLocation(name))
                .build();
        npcModule.addNpc(npc);

        return npc;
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
