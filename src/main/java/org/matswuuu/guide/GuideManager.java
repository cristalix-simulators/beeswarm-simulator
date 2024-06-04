package org.matswuuu.guide;

import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.dialog.IDialogModule;
import ru.cristalix.wada.module.flexiblenpc.IFlexibleNPC;
import ru.cristalix.wada.module.patharrows.PathArrow;
import ru.cristalix.wada.util.Color;

import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class GuideManager implements InitializableManager {

    Map<Integer, GuideNPC> npcs = new HashMap<>();
    WorldManager worldManager;

    @Override
    public void initialize() {
        for (val j : GsonUtility.readJsonArray("guide.json"))
            createNpc(j);

        val npc = npcs.get(0).npc();
        npc.setOnPlayerRightClick(p -> sendNextPath(p, 0));
        npc.setOnPlayerLeftClick(p -> sendNextPath(p, 0));
    }

    private void createNpc(JsonElement jsonElement) {
        val jsonObject = jsonElement.getAsJsonObject();
        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        List<String> dialogues = GsonUtility.getGsonList(jsonObject.get("dialogues"),
                new TypeToken<List<String>>(){}.getType());

        val dialogModule = Wada.get().getDialogModule();
        val dialogBuilder = dialogModule.dialogBuilder()
                .title(localizedName)
                .focused(true)
                .timeOut(0)
                .closeOnEsc(true)
                .addDialog(dialogues.getFirst());
        dialogues.removeFirst();
        for (val v : dialogues)
            dialogBuilder.addDialogAfterClick(v);
        val dialog = dialogBuilder.build();

        val location = worldManager.getLocation(name);
        val index = npcs.size();

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name(localizedName)
                .location(location)
                .onPlayerInteract((p, _) -> {
                    User user = p.getBungeePlayer();
                    if (index == user.getGuideIndex()) dialog.send(p);
                })
                .build();
        npcModule.addNpc(npc);

        val path = new PathArrow(location, Color.YELLOW);

        npcs.put(index, new GuideNPC(npc, path));
    }

    public void sendNextPath(Player player, int number) {
        System.out.println(number);
        User user = player.getBungeePlayer();
        val index = user.getGuideIndex();
        System.out.println(index);
        if ((index == -1) || (index != number)) return;

        npcs.get(index).path().remove(player);

        val nextIndex = index + 1;
        val next = npcs.get(nextIndex);
        user.setGuideIndex(next == null ? -1 : nextIndex);
        if (next != null) next.path().send(player);
    }

    public void start(Player player, int index) {
        npcs.get(index).path().send(player);

        for (val npc : npcs.values())
            npc.npc().addWhoCanView(player);
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        val user = event.getUser();
        val player = user.getPlayer();
        val index = user.getGuideIndex();

        if (index == -1)
            for (val v : npcs.values())
                v.npc().removeWhoCanView(player);
        else start(player, index);
    }

}
