package org.matswuuu.shop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.event.player.UserBeeSwarmLoadedEvent;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.Wada;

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

            for (val i : itemManager.sortItems(items))
                g.getItems().add((ShopItem) i);

            createNpc(g);
            shops.put(shopName, g);
        }

        UserModTransfer.registerUserChannel("bss:shop_scroll", this::scroll);
        UserModTransfer.registerUserChannel("bss:shop_buy", this::buy);
    }

    private void createNpc(Shop shop) {
        val pos = shop.getLoc();
        val loc = new Location(Bukkit.getWorld(shop.getWorld()), pos[0], pos[1], pos[2]).add(0.5, 0, 0.5);

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name("Продавец")
                .location(loc)
                .onPlayerRightClick(p -> {
                    User user = p.getBungeePlayer();
                    open(shop, user, 0);
                })
                .build();
        npcModule.addNpc(npc);
    }

    public Shop getShop(String name) {
        return shops.get(name);
    }

    public void open(Shop shop, User user, int index) {
        val shopItems = shop.getItems();
        val item = (ShopItem) shopItems.get(index);

        val buttonName = user.getItems().containsKey(item) ? "beeswarm.shop.equip" : "beeswarm.shop.buy";
        val outData = new UserModTransfer()
                .writeString(shop.getName())
                .writeString(buttonName)
                .writeInt(index)
                .writeString(item.getLocalizedName())
                .writeString(item.getWordDescription())
                .writeString(Utils.formatNumber(item.getPrice()));

        val stats = new StringBuilder();
        for (val entry : item.getStats().entrySet())
            stats.append(STR."§7\{entry.getKey().getName()} §c\{entry.getValue() * 100}%\n");

        outData.writeString(stats.toString());

        val entries = item.getShopCost().entrySet();
        for (val e : entries) {
            outData.writeString(e.getKey())
                    .writeInt(e.getValue());
        }

        outData.send("bss:shop_open", user);
    }

    public void scroll(User user, UserModTransfer data) {
        val shop = getShop(data.readString());
        val index = data.readInt();
        val shopItems = shop.getItems();

        val size = shopItems.size();
        if (index == size)
            open(shop, user, 0);
        else if (index < 0)
            open(shop, user, size - 1);
        else
            open(shop, user, index);
    }

    public void buy(User user, UserModTransfer data) {
        val shop = getShop(data.readString());
        val index = data.readInt();
        val shopItems = shop.getItems();
        val shopItem = shopItems.get(index);
        val price = shopItem.getPrice();
        val shopCost = shopItem.getShopCost();

        val items = user.getItems();

        if (items.containsKey(shopItem)) {
            new UserEquipShopItemEvent(user, shopItem).callEvent();

            Utils.sendMessage(user, "beeswarm.shop.playerquipeditem");
            return;
        }

        if (user.getHoney() < price) {
            Utils.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        for (val entry : shopCost.entrySet()) {
            val item = itemManager.getItem(entry.getKey());
            val amount = entry.getValue();

            if (!items.containsKey(item) || (items.get(item) < amount)) {
                Utils.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        Utils.sendMessage(user, "beeswarm.singleshop.success");

        user.setHoney(user.getHoney() - price);
        val entries = shopCost.entrySet();
        for (val e : entries)
                user.changeItemAmount(itemManager.getItem(e.getKey()), e.getValue());

        user.getItems().put(shopItem, 1);

        new UserEquipShopItemEvent(user, shopItem).callEvent();
    }

    @EventHandler
    public void onUserBeeSwarmLoaded(UserBeeSwarmLoadedEvent event) {
        val user = event.getUser();
        // todo: rewrite
        val items = user.getItems();
        val kitStart = new String[]{"scooper", "pouch"};
        for (val i : kitStart) {
            val item = (ShopItem) itemManager.getItem(i);

            items.put(item, 1);
            new UserEquipShopItemEvent(user, item).callEvent();
        }
    }

}
