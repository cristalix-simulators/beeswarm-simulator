package org.matswuuu.guide;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.world.WorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.npc.INpcModule;
import ru.cristalix.wada.module.patharrows.PathArrow;
import ru.cristalix.wada.util.Color;

import java.lang.reflect.Type;
import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class GuideService implements Listener {

    Map<Integer, GuideNPC> npcs = new HashMap<>();
//    INpcModule npcModule = Wada.get().getNpcModule();
//    WorldService worldService;

//    @Override
//    public void initialize() {
//        gsonManager.getGsonList("guide.json", GuideNPC.class);
//    }

    public void sendNextPath(Player player, int number) {
        User user = player.getBungeePlayer();
        val index = user.getGuideIndex();
        if ((index == -1) || (index != number)) return;

        val previousNpc = npcs.get(index);
        previousNpc.path().remove(player);
        previousNpc.npc().remove(player);

        val nextIndex = index + 1;
        val nextNpc = npcs.get(nextIndex);
        user.setGuideIndex(nextNpc == null ? -1 : nextIndex);
        if (nextNpc != null) {
            nextNpc.path().send(player);
            nextNpc.npc().send(player);
        }
    }

    public void start(Player player, int index) {
        if (index == -1) return;

//        val npc = npcs.get(index);
//        npc.path().send(player);
//        npc.npc().send(player);
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        val user = event.getUser();
        val player = user.getPlayer();
        val index = user.getGuideIndex();

        start(player, index);
    }

//    @Override
//    public GuideNPC deserialize(JsonElement json, Type type,
//                                JsonDeserializationContext context) {
//        val jsonObject = json.getAsJsonObject();
//        val name = jsonObject.get("name").getAsString();
//        List<String> dialogues = GsonUtility.getGsonList(jsonObject.get("dialogues"),
//                new TypeToken<List<String>>(){}.getType());
//
//        val dialogModule = Wada.get().getDialogModule();
//        val dialogBuilder = dialogModule.dialogBuilder()
//                .title("beeswarm.npc.guide.name")
//                .focused(true)
//                .timeOut(0)
//                .closeOnEsc(true)
//                .onAnswer(p -> sendNextPath(p, 0))
//                .addDialog(dialogues.getFirst());
//        dialogues.removeFirst();
//        for (val v : dialogues)
//            dialogBuilder.addDialogAfterClick(v);
//        val dialog = dialogBuilder.build();
//
//        val location = worldService.getLocation(name);
//        val index = npcs.size();
//
//        val npc = npcModule.createNpc(location, "beeswarm.npc.guide.name", "", true, p -> {
//            User user = p.getBungeePlayer();
//            if (index == user.getGuideIndex()) dialog.send(p);
//        });
//
//        val path = new PathArrow(location, Color.YELLOW);
//        val guideNpc = new GuideNPC(npc, path);
//        npcs.put(index, guideNpc);
//
//        return guideNpc;
//    }

}
