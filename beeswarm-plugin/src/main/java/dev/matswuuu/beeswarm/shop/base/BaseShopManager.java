package dev.matswuuu.beeswarm.shop.base;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemFlag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BaseShopManager implements Listener {

    Map<String, BaseShop> shops = new HashMap<>();
    UserRepository userRepository;
    UserDataService userDataService;
    BeeSwarmWorldService beeSwarmWorldService;
    ItemService itemService;
    BeeService beeService;
//
//    @Override
//    public void initialize() {
//        List<BaseShop> gsonList = gsonManager.getGsonList("shop/shop.json", BaseShop.class);
//        for (var shop : gsonList) {
//            var shopName = shop.getName();
//            var items = itemService.getItems(AbstractShopItem.class).stream()
//                    .filter(i -> i.getShop().equals(shopName))
//                    .collect(Collectors.toList());
//
//            var baseShopItemsData = itemService.sortItems(items).stream()
//                    .map(AbstractShopItem::getBaseShopItemData).toList();
//            shop.getItems().addAll(baseShopItemsData);
//            shops.put(shopName, shop);
//        }
//    }

    private void preOpen(BaseShop shop, User user) {
        new PlayerStartNextGuideStageEvent(user.getPlayer(), 4).callEvent();
        if (beeService.countBees(user) < shop.getBeesRequired()) return;
//
//        new AdvancedModTransfer()
//                .writeString(shop.getName())
//                .send("bss:shop_pre_open", user);
    }

//    @MessageHandler("bss:request_preview")
//    private void openPreview(Player player, AdvancedModTransfer data) {
//        var name = data.readString();
//        var shop = shops.get(name);
//
//        var outData = new AdvancedModTransfer().writeString(shop.getName());
//
//        for (var baseShopItemData : shop.getItems()) {
//            var item = itemService.getItem(baseShopItemData.item());
//            var localizedName = item.getLocalizedName();
//            outData.writeInt(shop.getItems().indexOf(baseShopItemData))
//                    .writeString(localizedName)
//                    .writeLong(baseShopItemData.price());
//
//            var itemStack = baseShopItemData.itemStack();
//            if (itemStack == null) {
//                itemStack = Utils.getTexturedItemStack(name);
//                itemStack.setType(Material.CLAY_BALL);
//                itemStack.addItemFlags(ItemFlag.values());
//
//                var itemMeta = itemStack.getItemMeta();
//                itemMeta.setDisplayName(localizedName);
//                itemStack.setItemMeta(itemMeta);
//
//                outData.writeItem(itemStack);
//            } else
//                outData.writeItem(baseShopItemData.itemStack());
//        }
//
//        outData.send("bss:shop_preview_open", player);
//    }
//
//    @MessageHandler("bss:request_item")
//    private void open(Player player, AdvancedModTransfer data) {
//        var user = userDataService.getUser(player);
//        var name = data.readString();
//        var itemIndex = data.readInt();
//        var childIndex = data.readInt();
//
//        var shop = shops.get(name);
//        var baseShopItemData = shop.getItems().get(itemIndex);
//        var item = itemService.getItem(baseShopItemData.item());
//        var itemName = item.getName();
//        var limitedItemsPurchased = user.getLimitedItemsPurchased();
//        var canPurchase = limitedItemsPurchased.containsKey(itemName) &&
//                limitedItemsPurchased.get(itemName) == baseShopItemData.limit();
//
//        var outData = new AdvancedModTransfer()
//                .writeString(name)
//                .writeInt(childIndex)
//                .writeString(item.getDescription())
//                .writeBoolean(canPurchase);
//
//        for (var e : baseShopItemData.shopCost().entrySet())
//            outData.writeString(e.getKey())
//                    .writeInt(e.getValue());
//
//        outData.send("bss:shop_open_item", user);
//    }
//
//    @MessageHandler("bss:request_upd_item")
//    private void updateItem(Player player, AdvancedModTransfer data) {
//        var user = userDataService.getUser(player);
//        var name = data.readString();
//        var itemIndex = data.readInt();
//        var childIndex = data.readInt();
//
//        var shop = shops.get(name);
//        var baseShopItemData = shop.getItems().get(itemIndex);
//        var itemName = itemService.getItem(baseShopItemData.item()).getName();
//        var limitedItemsPurchased = user.getLimitedItemsPurchased();
//        var canPurchase = limitedItemsPurchased.containsKey(itemName) &&
//                limitedItemsPurchased.get(itemName) == baseShopItemData.limit();
//
//        new AdvancedModTransfer()
//                .writeString(name)
//                .writeInt(childIndex)
//                .writeBoolean(canPurchase)
//                .send("bss:shop_update_item", user);
//    }
//
//    @MessageHandler("bss:shop_buy")
//    public void buy(Player player, AdvancedModTransfer data) { // todo: move to event
//        var user = userDataService.getUser(player);
//        var shop = shops.get(data.readString());
//        var baseShopData = shop.getItems().get(data.readInt());
//        var price = baseShopData.price();
//        var item = itemService.getItem(baseShopData.item());
//        var itemName = item.getName();
//        var userLimitedItemsPurchased = user.getLimitedItemsPurchased();
//
//        if (userLimitedItemsPurchased.containsKey(itemName) &&
//                item instanceof AbstractShopItem shopItem) {
//            new UserEquipShopItemEvent(user, shopItem).callEvent();
//            MessageUtil.sendMessage(user, "beeswarm.shop.playerquipeditem");
//            return;
//        }
//
//        var limit = baseShopData.limit();
//        if (userLimitedItemsPurchased.containsKey(itemName) &&
//                userLimitedItemsPurchased.get(itemName) == limit) {
//            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
//            return;
//        }
//
//        if (user.getHoney() < price) {
//            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
//            return;
//        }
//
//        var shopCost = baseShopData.shopCost();
//        var userItems = user.getItems();
//        for (var entry : shopCost.entrySet()) {
//            var i = itemService.getItem(entry.getKey());
//            var amount = entry.getValue();
//
//            if (!userItems.containsKey(i) || (userItems.get(i) < amount)) {
//                MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughitems");
//                return;
//            }
//        }
//
//        if (limit != -1) userLimitedItemsPurchased.merge(itemName, 1, Integer::sum);
//
//        user.setHoney(user.getHoney() - price);
//        userRepository.changeItemAmount(user, shopCost);
//        userRepository.changeItemAmount(user, item, 1);
//
//        MessageUtil.sendMessage(user, "beeswarm.singleshop.success");
//        log.info("{}({}) bought {}",
//                user.getPlayer().getName(), user.getId(), item.getName());
//
//        if (item instanceof AbstractShopItem shopItem)
//            new UserEquipShopItemEvent(user, shopItem).callEvent();
//    }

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
