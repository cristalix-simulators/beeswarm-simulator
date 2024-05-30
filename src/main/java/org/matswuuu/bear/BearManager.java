package org.matswuuu.bear;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.bukkit.entity.Player;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.bear.quest.QuestManager;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.GsonSerializer;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.flexiblenpc.IFlexibleNPC;

import java.io.File;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class BearManager implements InitializableManager, JsonDeserializer<Bear> {

    Map<String, AbstractBear> bears = new HashMap<>();
    GsonManager gsonManager;
    WorldManager worldManager;
    QuestManager questManager;

    @Override
    public void initialize() {
        val files = FileUtils.listFiles(new File(BeeSwarmPlugin.CONFIG_PATH, "bear"), new String[]{"json"}, false);
        for (val file : files) {
            val bear = gsonManager.getGson(file, Bear.class);
            addBear(bear, p -> npcClick(p, bear));
        }
    }

    public void addBear(AbstractBear bear, Consumer<Player> onClick) {
        bears.put(bear.getName(), bear);

        val npc = createNpc(bear);
        npc.setOnPlayerRightClick(onClick);
    }

    @Override
    public Bear deserialize(JsonElement json, Type type,
                            JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();

        val quests = new LinkedHashMap<String, JsonElement>();
        for (val q : jsonObject.get("quests").getAsJsonArray())
            quests.put(q.getAsJsonObject().get("name").getAsString(), q);

        return new Bear(name, localizedName, quests);
    }

    public IFlexibleNPC createNpc(AbstractBear bear) {
        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name(bear.getLocalizedName())
                .location(worldManager.getLocation(bear.getName()))
                .build();
        npcModule.addNpc(npc);

        return npc;
    }

    public Quest getQuest(Bear bear, int index) {
        val questsList = bear.getQuests().values().stream().toList();
        val questJson = questsList.get(index);

        if (questJson == null) return questManager.getEndQuest();
        return gsonManager.getGson(questJson, Quest.class);
    }

    public Quest getQuest(Bear bear, String name) {
        val questsNames = bear.getQuests().keySet().stream().toList();
        val index = questsNames.indexOf(name);

        return getQuest(bear, index + 1);
    }

    private void npcClick(Player player, Bear bear) {
        User user = player.getBungeePlayer();
        val pair = user.getQuests().get(bear.getName());
        val quest = pair == null ? null : pair.getSecond();

        if (quest == null)
            questManager.startQuest(user, bear, getQuest(bear, 0));
        else if (quest.getState() == Quest.State.FINISHED)
            questManager.startQuest(user, bear, getQuest(bear, quest.getName()));
        else if (quest.getState() == Quest.State.COMPLETED)
            questManager.endQuest(user, bear, quest);
        else
            questManager.showDuring(player, quest);
    }

}
