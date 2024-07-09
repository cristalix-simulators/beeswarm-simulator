package org.matswuuu.shop.base;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.guide.GuideService;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.item.ItemService;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.data.User;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BaseShopManager implements MessageListener, InitializableManager, JsonDeserializer<BaseShop> {

    Map<String, BaseShop> shops = new HashMap<>();
    GsonManager gsonManager;
    UserRepository userRepository;
    UserDataService userDataService;
    BeeSwarmWorldService beeSwarmWorldService;
    ItemService itemService;
    BeeService beeService;
    GuideService guideService;

    @Override
    public void initialize() {
        List<BaseShop> gsonList = gsonManager.getGsonList("shop/shop.json", BaseShop.class);
        for (var shop : gsonList) {
            var shopName = shop.getName();
            var items = itemService.getItems(AbstractShopItem.class).stream()
                    .filter(i -> i.getShop().equals(shopName))
                    .collect(Collectors.toList());

            var baseShopItemsData = itemService.sortItems(items).stream()
                    .map(AbstractShopItem::getBaseShopItemData).toList();
            shop.getItems().addAll(baseShopItemsData);
            shops.put(shopName, shop);
        }
    }

    private void preOpen(BaseShop shop, Player player) {
        guideService.sendNextPath(player, 4);

        User user = player.getBungeePlayer();
        if (beeService.countBees(user) < shop.getBeesRequired()) return;

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .send("bss:shop_pre_open", player);
    }

    @MessageHandler(channel = "bss:request_preview")
    private void openPreview(Player player, AdvancedModTransfer data) {
        var name = data.readString();
        var shop = shops.get(name);

        var outData = new AdvancedModTransfer().writeString(shop.getName());

        for (var baseShopItemData : shop.getItems()) {
            var item = itemService.getItem(baseShopItemData.item());
            var localizedName = item.getLocalizedName();
            outData.writeInt(shop.getItems().indexOf(baseShopItemData))
                    .writeString(localizedName)
                    .writeLong(baseShopItemData.price());

            var itemStack = baseShopItemData.itemStack();
            if (itemStack == null) {
                itemStack = Utils.getTexturedItemStack(name);
                itemStack.setType(Material.CLAY_BALL);
                itemStack.addItemFlags(ItemFlag.values());

                var itemMeta = itemStack.getItemMeta();
                itemMeta.setDisplayName(localizedName);
                itemStack.setItemMeta(itemMeta);

                outData.writeItem(itemStack);
            } else
                outData.writeItem(baseShopItemData.itemStack());
        }

        outData.send("bss:shop_preview_open", player);
    }

    @MessageHandler(channel = "bss:request_item")
    private void open(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var name = data.readString();
        var itemIndex = data.readInt();
        var childIndex = data.readInt();

        var shop = shops.get(name);
        var baseShopItemData = shop.getItems().get(itemIndex);
        var item = itemService.getItem(baseShopItemData.item());
        var itemName = item.getName();
        var limitedItemsPurchased = user.getLimitedItemsPurchased();
        var canPurchase = limitedItemsPurchased.containsKey(itemName) &&
                limitedItemsPurchased.get(itemName) == baseShopItemData.limit();

        var outData = new AdvancedModTransfer()
                .writeString(name)
                .writeInt(childIndex)
                .writeString(item.getDescription())
                .writeBoolean(canPurchase);

        for (var e : baseShopItemData.shopCost().entrySet())
            outData.writeString(e.getKey())
                    .writeInt(e.getValue());

        outData.send("bss:shop_open_item", user);
    }

    @MessageHandler(channel = "bss:request_upd_item")
    private void updateItem(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var name = data.readString();
        var itemIndex = data.readInt();
        var childIndex = data.readInt();

        var shop = shops.get(name);
        var baseShopItemData = shop.getItems().get(itemIndex);
        var itemName = itemService.getItem(baseShopItemData.item()).getName();
        var limitedItemsPurchased = user.getLimitedItemsPurchased();
        var canPurchase = limitedItemsPurchased.containsKey(itemName) &&
                limitedItemsPurchased.get(itemName) == baseShopItemData.limit();

        new AdvancedModTransfer()
                .writeString(name)
                .writeInt(childIndex)
                .writeBoolean(canPurchase)
                .send("bss:shop_update_item", user);
    }

    @MessageHandler(channel = "bss:shop_buy")
    public void buy(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var name = data.readString();
        var shop = shops.get(name);
        var index = data.readInt();
        var baseShopData = shop.getItems().get(index);
        var limit = baseShopData.limit();
        var price = baseShopData.price();
        var item = itemService.getItem(baseShopData.item());
        var itemName = item.getName();
        var shopCost = baseShopData.shopCost();
        var userItems = user.getItems();
        var userLimitedItemsPurchased = user.getLimitedItemsPurchased();

        if (userLimitedItemsPurchased.containsKey(itemName) && item instanceof AbstractShopItem shopItem) {
            new UserEquipShopItemEvent(user, shopItem).callEvent();

            MessageUtil.sendMessage(user, "beeswarm.shop.playerquipeditem");
            return;
        }

        if (userLimitedItemsPurchased.containsKey(itemName) &&
                userLimitedItemsPurchased.get(itemName) == limit) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return;
        }

        if (user.getHoney() < price) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        for (var entry : shopCost.entrySet()) {
            var i = itemService.getItem(entry.getKey());
            var amount = entry.getValue();

            if (!userItems.containsKey(i) || (userItems.get(i) < amount)) {
                MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        if (limit != -1)
            userLimitedItemsPurchased.merge(itemName, 1, Integer::sum);

        MessageUtil.sendMessage(user, "beeswarm.singleshop.success");

        user.setHoney(user.getHoney() - price);
        for (var e : shopCost.entrySet())
            userRepository.changeItemAmount(user, itemService.getItem(e.getKey()), e.getValue());

        userRepository.changeItemAmount(user, item, 1);

        log.info("{}({}) bought {}",
                user.getPlayer().getName(), user.getId(), item.getName());

        if (item instanceof AbstractShopItem shopItem)
            new UserEquipShopItemEvent(user, shopItem).callEvent();
    }

    @Override
    public BaseShop deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var localizedName = jsonObject.get("localizedName").getAsString();
//        var location = beeSwarmWorldService.getLocation(name);
//        var beesRequired = beeSwarmWorldService.getWorldData(location.getWorld()).getBeesRequired();
//
//        var shop = new BaseShop(name, localizedName, beesRequired);
//
//        if (jsonObject.has("items")) {
//            var items = shop.getItems();
//            for (var j : jsonObject.get("items").getAsJsonArray()) {
//                var obj = j.getAsJsonObject();
//                var item = obj.get("name").getAsString();
//                var price = obj.has("price") ? jsonObject.get("price").getAsLong() : 0;
//                var shopCost = GsonUtility.getItemMap(obj.get("shopCost"));
//                var limit = obj.get("limit").getAsInt();
//
//                items.add(new BaseShopItemData(item, null, price, shopCost, limit));
//            }
//        }
//
//        var npcModule = Wada.get().getFlexibleNPCManager();
//        var npc = npcModule.npcBuilder()
//                .skinFromUrl(Utils.getPngStorageUrl("entity/other/shopskin"))
//                .name("beeswarm.npc.seller.name")
//                .location(location)
//                .onPlayerRightClick(p -> preOpen(shop, p))
//                .build();
//        npcModule.addNpc(npc);
//
//        return shop;
        return null;
    }

}
