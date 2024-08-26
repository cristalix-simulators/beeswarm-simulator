package dev.matswuuu.beeswarm.shop.base;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class LargeShopManager implements Listener {

    ObjectMapper objectMapper;
    @Qualifier("largeShops")
    Map<String, LargeShop> shops;


    UserRepository userRepository;
    BeeSwarmWorldService beeSwarmWorldService;
    ItemService itemService;
    BeeService beeService;

    @GenericEventHandler
    public void onUserPreOpenShop(UserPreOpenShopEvent<LargeShop> event) {
        var user = event.getGamePlayer();
        var shop = event.getShop();
        if (ObjectUtils.countNotNull(user.getBees()) < shop.getBeesRequired()) return;

        new PlayerStartNextGuideStageEvent(user.getPlayer(), 4).callEvent();
        ModTransferManager.get().send(ModTransferChannel.LARGE_SHOP_PRE_OPEN, user, shop.getName());
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_PREVIEW)
    public void onRequestPreview(@Sender Player player, String shopName) {
        var args = new ArrayList<>();


        args.add(shopName);
        for (var item : shops.get(shopName).getItems()) {
            var itemName = item.getItemName();
            var json = itemService.getJson(itemName);

            var localizedName = json.has("localizedName") ?
                    json.get("localizedName").getAsString() : itemName;

            Collections.addAll(args,
                    itemName,
                    ItemUtil.getInventoryLocalizedName(localizedName),
                    item.getHoneyPrice()
            );
        }

        ModTransferManager.get().send(ModTransferChannel.LARGE_SHOP_OPEN_PREVIEW,
                player, args.toArray());
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_FULL)
    @SneakyThrows
    public void onRequestFull(@Sender User user, String shopName, String itemName) {
        var json = itemService.getJson(itemName);
        var localizedName = json.has("localizedName") ?
                json.get("localizedName").getAsString() : itemName;
        Map<Stats, Double> buffs = json.has("buffs") ?
                GlobalSerializers.fromJson(json.get("buffs"), new TypeToken<Map<Stats, Double>>(){}.getType()) : Map.of();
        var data = shops.get(shopName).getItem(itemName);

        ModTransferManager.get().send(ModTransferChannel.LARGE_SHOP_OPEN_FULL, user,
            shopName,
            itemName,
            ItemUtil.getCharacteristics(buffs, true),
            data.getItemPrice(),
            !user.getLimitedItemsPurchased().containsKey(itemName)
        );
    }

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

}
