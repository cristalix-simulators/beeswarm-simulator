package dev.matswuuu.beeswarm.shop;

import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.item.shopitem.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.item.shopitem.tool.Tool;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.product.Product;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.*;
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
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LargeShopManager {

    ItemService itemService;
    ShopService shopService;
    StatService statService;

    private boolean isLarge(Shop<?> shop) {
        return shop.getItems().size() != 1;
    }

    @GenericEventHandler
    public void onUserPreOpenShop(UserPreOpenShopEvent<Shop<?>> event) {
        var user = event.getGamePlayer();
        var shop = event.getShop();

        if (ObjectUtils.countNotNull(user.getBees()) >= shop.getBeesRequired()) {
            ModTransferManager.get().send(
                    ModTransferChannel.LARGE_SHOP_PRE_OPEN, user, shop.getName());
        }
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_PREVIEW)
    public void onRequestPreview(@Sender Player player, String shopName) {
        var shop = shopService.getShop(shopName, Shop.class);
        if (!isLarge(shop)) return;

        var args = new ArrayList<>();
        var products = (List<Product>) shop.getItems();

        args.add(shopName);
        for (var item : products) {
            var itemName = item.getItemName();
            var json = itemService.getJson(itemName);
            var itemClass = itemService.getItemClass(itemName);

            Equipment part = null;
            if (itemClass == Tool.class) part = Equipment.TOOL;
            else if (itemClass == Sprinkler.class) part = Equipment.SPRINKLER;
            else if (json.has("part")) part = Equipment.valueOf(json.get("part").getAsString());

            Collections.addAll(args,
                    itemName,
                    part == null ? "" : part.toString().toLowerCase()
            );
        }

        ModTransferManager.get().send(
                ModTransferChannel.LARGE_SHOP_OPEN_PREVIEW, player, args.toArray());
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_UPDATE)
    public void onRequestUpdate(@Sender User user, String shopName) {
        var shop = shopService.getShop(shopName, Shop.class);
        if (!isLarge(shop)) return;

        var equipment = user.getEquipment();
        var equippedItems = equipment.values().stream()
                .map(AbstractItem::getName)
                .filter(name -> shop.getItem(name) != null)
                .toList();

        ModTransferManager.get().send(
                ModTransferChannel.LARGE_SHOP_UPDATE, user, shopName, equippedItems);
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_FULL)
    @SneakyThrows
    public void onRequestFull(@Sender User user, String shopName, String itemName) {
        var json = itemService.getJson(itemName);
        Map<String, Float> buffs = json.has("buffs") ?
                GlobalSerializers.fromJson(json.get("buffs"),
                        new TypeToken<Map<String, Float>>(){}.getType()) : Map.of();
        var itemData = shopService.getShop(shopName, Shop.class).getItem(itemName);
        var userItems = user.getItems();
        var userLimitedItems = user.getLimitedItemsPurchased();
        var alreadyEquipped = user.getEquipment().values().stream()
                        .anyMatch(item -> item.getName().equals(itemName));

        ModTransferManager.get().send(ModTransferChannel.LARGE_SHOP_OPEN_FULL, user,
            shopName,
            itemName,
            itemData.getHoneyPrice(),
            statService.getCharacteristics(buffs, true),
            itemData.getItemPrice(),
            userLimitedItems.getOrDefault(itemName, 0L) == itemData.getLimit(),
            alreadyEquipped,
            userItems.containsKey(itemName) && userItems.get(itemName) instanceof AbstractShopItem
        );
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_UPDATE_ITEM)
    public void onRequestUpdateItem(@Sender User user, String shopName, String itemName) {
        var userItems = user.getItems();
        var userLimitedItems = user.getLimitedItemsPurchased();
        var itemData = shopService.getShop(shopName, Shop.class).getItem(itemName);

        ModTransferManager.get().send(ModTransferChannel.SHOP_UPDATE_ITEM, user,
                shopName,
                itemName,
                userLimitedItems.getOrDefault(itemName, 0L) == itemData.getLimit(),
                userItems.containsKey(itemName) && userItems.get(itemName) instanceof AbstractShopItem
        );
    }

}
