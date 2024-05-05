package org.matswuuu.shop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.Wada;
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

            for (val i : itemManager.sortItems(items))
                g.getItems().add((ShopItem) i);

            createNpc(g);
            shops.put(shopName, g);
        }

        UserModTransfer.registerUserChannel("bss:shop_buy", this::buy);
        UserModTransfer.registerPlayerChannel("bss:request_preview", this::openPreview);
        UserModTransfer.registerUserChannel("bss:request_item", this::open);
        UserModTransfer.registerUserChannel("bss:request_upd_item", this::updateItem);
    }

    private void createNpc(Shop shop) {
        val pos = shop.getLoc();
        val loc = new Location(Bukkit.getWorld(shop.getWorld()), pos[0], pos[1], pos[2]).add(0.5, 0, 0.5);

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name("Продавец")
                .location(loc)
                .onPlayerRightClick(p -> preOpen(shop, p))
                .build();
        npcModule.addNpc(npc);
    }

    private Shop getShop(String name) {
        return shops.get(name);
    }

    private void preOpen(Shop shop, Player player) {
        new UserModTransfer()
                .writeString(shop.getName())
                .send("bss:shop_pre_open", player);
    }

    private void openPreview(Player player, UserModTransfer data) {
        val name = data.readString();
        val shop = getShop(name);

        val outData = new UserModTransfer().writeString(shop.getName());

        for (val i : shop.getItems())
            outData.writeInt(i.getIndex())
                    .writeString(i.getLocalizedName())
                    .writeString(Utils.formatNumber(i.getPrice()))
                    .writeItem(i.getItemStack());

        outData.send("bss:shop_preview_open", player);
    }

    private void open(User user, UserModTransfer data) {
        val name = data.readString();
        val itemIndex = data.readInt();
        val childIndex = data.readInt();

        val item = (ShopItem) itemManager.getItem(itemIndex);
        val purchased = user.getItems().containsKey(item);

        val outData = new UserModTransfer()
                .writeString(name)
                .writeInt(childIndex)
                .writeString(item.getWordDescription())
                .writeBoolean(purchased);

        for (val e : item.getShopCost().entrySet())
            outData.writeString(e.getKey())
                    .writeInt(e.getValue());

        outData.send("bss:shop_open_item");
    }

    private void updateItem(User user, UserModTransfer data) {
        val name = data.readString();
        val itemIndex = data.readInt();
        val childIndex = data.readInt();

        val item = itemManager.getItem(itemIndex);
        val purchased = user.getItems().containsKey(item);

        new ModTransfer()
                .writeString(name)
                .writeInt(childIndex)
                .writeBoolean(purchased)
                .send("bss:shop_update_item");
    }

    public void buy(User user, UserModTransfer data) {
        val index = data.readInt();
        val shopItem = (ShopItem) itemManager.getItem(index);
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
        for (val e : shopCost.entrySet())
                user.changeItemAmount(itemManager.getItem(e.getKey()), e.getValue());

        user.getItems().put(shopItem, 1);

        new UserEquipShopItemEvent(user, shopItem).callEvent();
    }

}
