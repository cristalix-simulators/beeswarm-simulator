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
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.structures.WorldManager;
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

    Set<UUID> active = new HashSet<>();
    List<PathArrow> paths = new ArrayList<>();
    IDialogModule dialogModule = Wada.get().getDialogModule();

    WorldManager worldManager;
    ItemManager itemManager;

    @NonFinal
    List<String> kitStart;
    @NonFinal
    PathArrow firstNpcPath;

    @Override
    public void initialize() {
        val json = GsonUtility.readJsonObject("guide.json");
        kitStart = GsonUtility.getGsonList(json.get("kitStart"),
                new TypeToken<List<String>>(){}.getType());
        kitStart.add("bubblewand");

        firstNpcPath = createPath(json.get("firstNpcLocation"));
        val hivePath = createPath(json.get("hiveLocation"));

        val beekeeperNpc = createNpc(json.get("beekeeperNPC"));
        beekeeperNpc.setOnPlayerRightClick(p -> {
            firstNpcPath.remove(p);
            User user = p.getBungeePlayer();

            val items = user.getItems();
            for (val i : kitStart) {
                val item = (AbstractShopItem) itemManager.getItem(i);

                items.put(item, 1);
                new UserEquipShopItemEvent(user, item).callEvent();
            }

            hivePath.send(p);
        });


        val hiveNpc = createNpc(json.get("hiveNpc"));
        hiveNpc.setOnPlayerRightClick(hivePath::remove);
    }

    private IFlexibleNPC createNpc(JsonElement jsonElement) {
        val jsonObject = jsonElement.getAsJsonObject();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val location = worldManager.getLocation(jsonObject.get("location"));
        List<String> dialogues = GsonUtility.getGsonList(jsonObject.get("dialogues"),
                new TypeToken<List<String>>(){}.getType());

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

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name(localizedName)
                .location(location)
                .onPlayerInteract((p, i) -> dialog.send(p))
                .build();
        npcModule.addNpc(npc);

        return npc;
    }

    private PathArrow createPath(JsonElement json) {
        val location = worldManager.getLocation(json);
        return new PathArrow(location, Color.YELLOW);
    }

    public void start(Player player) {
        active.add(player.getUniqueId());

        new AdvancedModTransfer()
                .writeBoolean(true)
                .send("bss:guide");

        firstNpcPath.send(player);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val items = user.getItems();
        for (val i : kitStart) {
            val item = (AbstractShopItem) itemManager.getItem(i);

            items.put(item, 1);
            new UserEquipShopItemEvent(user, item).callEvent();
        }

        start(user.getPlayer());
    }

}
