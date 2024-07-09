package org.matswuuu.guide;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
        var index = user.getGuideIndex();
        if ((index == -1) || (index != number)) return;

        var previousNpc = npcs.get(index);
        previousNpc.path().remove(player);
        previousNpc.npc().remove(player);

        var nextIndex = index + 1;
        var nextNpc = npcs.get(nextIndex);
        user.setGuideIndex(nextNpc == null ? -1 : nextIndex);
        if (nextNpc != null) {
            nextNpc.path().send(player);
            nextNpc.npc().send(player);
        }
    }

    public void start(Player player, int index) {
        if (index == -1) return;

//        var npc = npcs.get(index);
//        npc.path().send(player);
//        npc.npc().send(player);
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        var user = event.getUser();
        var player = user.getPlayer();
        var index = user.getGuideIndex();

        start(player, index);
    }

//    @Override
//    public GuideNPC deserialize(JsonElement json, Type type,
//                                JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//        var name = jsonObject.get("name").getAsString();
//        List<String> dialogues = GsonUtility.getGsonList(jsonObject.get("dialogues"),
//                new TypeToken<List<String>>(){}.getType());
//
//        var dialogModule = Wada.get().getDialogModule();
//        var dialogBuilder = dialogModule.dialogBuilder()
//                .title("beeswarm.npc.guide.name")
//                .focused(true)
//                .timeOut(0)
//                .closeOnEsc(true)
//                .onAnswer(p -> sendNextPath(p, 0))
//                .addDialog(dialogues.getFirst());
//        dialogues.removeFirst();
//        for (var v : dialogues)
//            dialogBuilder.addDialogAfterClick(v);
//        var dialog = dialogBuilder.build();
//
//        var location = worldService.getLocation(name);
//        var index = npcs.size();
//
//        var npc = npcModule.createNpc(location, "beeswarm.npc.guide.name", "", true, p -> {
//            User user = p.getBungeePlayer();
//            if (index == user.getGuideIndex()) dialog.send(p);
//        });
//
//        var path = new PathArrow(location, Color.YELLOW);
//        var guideNpc = new GuideNPC(npc, path);
//        npcs.put(index, guideNpc);
//
//        return guideNpc;
//    }

}
