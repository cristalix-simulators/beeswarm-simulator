package org.matswuuu.shop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.events.item.PlayerEquipShopItemEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.armor.ArmorManager;
import org.matswuuu.item.shopitem.sprinkler.SprinklerManager;
import org.matswuuu.item.shopitem.tool.ToolManager;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.npc.Npc;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;
import java.util.stream.Collectors;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ShopManager implements Listener {
    Map<String, Shop> shops = new HashMap<>();
    WorldsManager worldsManager;
    UserManager userManager;
    ItemManager itemManager;

    @Inject
    public ShopManager(WorldsManager worldsManager, UserManager userManager,
                       ItemManager itemManager) {
        this.worldsManager = worldsManager;
        this.userManager = userManager;
        this.itemManager = itemManager;

        List<Shop> gsonList = GsonUtility.getGsonList("shop/shop.json");
        for (val g : gsonList) {
            val shopName = g.getName();
            val items = itemManager.getItemMap().values().stream()
                    .filter(i -> i instanceof ShopItem)
                    .filter(i -> ((ShopItem) i).getShop().equals(shopName))
                    .collect(Collectors.toSet());

            val sortedItems = itemManager.sortItems(items);
            for (val i : sortedItems)
                g.getItems().add((ShopItem) i);

            createNpc(g);
            shops.put(shopName, g);
        }

        ModTransfer.registerChannel("bss:shop_scroll", (p, data) ->
                scroll(getShop(data.readString()), p, data.readInt()));
        ModTransfer.registerChannel("bss:shop_buy", (p, data) ->
                buy(getShop(data.readString()), p, data.readInt()));
    }

    private void createNpc(Shop shop) {
        val loc = shop.getLoc();
        val npcModule = Wada.get().getNpcModule();
        val locationWorld = worldsManager.getLocationWorld(shop.getWorld());

        npcModule.createGlobalNpc(
                new Location(locationWorld.getWorld(), loc[0], loc[1], loc[2]),
                "Продавец",
                "https://pw.cristalix.gg/data/technical/kostyl_get_skin?uuid=" + shop.getUuid(),
                Npc.SkinType.DEFAULT,
                true,
                (p) -> open(shop, p, 0));
    }

    public Shop getShop(String name) {
        return shops.get(name);
    }

    public void open(Shop shop, Player player, int index) {
        User user = player.getBungeePlayer();

        val shopItems = shop.getItems();
        val item = (ShopItem) shopItems.get(index);

        val loc = item.getLoc();
        val locationWorld = worldsManager.getLocationWorld(shop.getWorld());
        val location = new Location(locationWorld.getWorld(), loc[0], loc[1], loc[2], loc[3], loc[4]);
        player.teleport(location.toCenterLocation());

        val buttonName = user.getItems().containsKey(item) ? "Экипироовать" : "Купить";
        val data = new ModTransfer()
                .writeString(shop.getName())
                .writeString(buttonName)
                .writeInt(index)
                .writeString(item.getLocalizedName())
                .writeString(item.getWordDescription())
                .writeString(Utils.format(item.getPrice()));

        val stats = new StringBuilder();
        for (val entry : item.getStats().entrySet()) {
            stats.append("§7")
                    .append(entry.getKey().getName())
                    .append(" §c")
                    .append(entry.getValue() * 100)
                    .append("%\n");
        }
        data.writeString(stats.toString());

        val entries = item.getShopCost().entrySet();
        for (val e : entries) {
            data.writeString(e.getKey());
            data.writeInt(e.getValue());
        }

        data.send("bss:shop_open", player);
    }

    public void scroll(Shop shop, Player player, int index) {
        val shopItems = shop.getItems();

        val size = shopItems.size();
        if (index == size)
            open(shop, player, 0);
        else if (index < 0)
            open(shop, player, size - 1);
        else
            open(shop, player, index);
    }

    public void buy(Shop shop, Player player, int index) {
        val shopItems = shop.getItems();
        val shopItem = (ShopItem) shopItems.get(index);
        val price = shopItem.getPrice();
        val shopCost = shopItem.getShopCost();

        User user = player.getBungeePlayer();
        val items = user.getItems();

        if (items.containsKey(shopItem)) {
            new PlayerEquipShopItemEvent(player, shopItem).callEvent();

            Anime.killboardMessage(player, "§aВы экипировали предмет");
            return;
        }

        if (user.getHoney() < price) {
            Anime.killboardMessage(player, "§cНедостаточно мёда");
            return;
        }

        for (val entry : shopCost.entrySet()) {
            val item = itemManager.getItem(entry.getKey());
            val amount = entry.getValue();

            if (!items.containsKey(item) || (items.get(item) < amount)) {
                Anime.killboardMessage(player, "§cНедостаточно предметов");
                return;
            }
        }

        Anime.killboardMessage(player, "§aВы купили предмет");

        user.setHoney(user.getHoney() - price);
        val entries = shopCost.entrySet();
        for (val e : entries)
                userManager.removeItem(user, e.getKey(), e.getValue());

        user.getItems().put(shopItem, 1);

        new PlayerEquipShopItemEvent(player, shopItem).callEvent();
    }

    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val items = user.getItems();
        val kitStart = new String[]{"scooper", "pouch"};
        for (val i : kitStart) {
            val item = (ShopItem) itemManager.getItem(i);

            items.put(item, 1);
            new PlayerEquipShopItemEvent(player, item).callEvent();
        }
    }
}
