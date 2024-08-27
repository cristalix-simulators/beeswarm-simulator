package dev.matswuuu.beeswarm.shop.base;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.shop.AbstractShop;
import dev.matswuuu.beeswarm.shop.ShopManager;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.*;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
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
import ru.cristalix.wada.Wada;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class LargeShopManager implements ShopManager<LargeShop>, Listener {

    GameWorldService gameWorldService;
    ItemService itemService;
    UserRepository userRepository;
    ShopService shopService;

    @Override
    public void setupShop(LargeShop shop) {
        var npcModule = Wada.get().getFlexibleNPCManager();
        var npc = npcModule.npcBuilder()
                .skinFromUrl(Utils.getPngStorageUrl("entity/other/shop-skin"))
                .name("beeswarm.npc.seller.name")
                .location(gameWorldService.getUniquePointLocation(shop.getName()))
                .onPlayerRightClick(player ->
                        new UserPreOpenShopEvent<>(UserUtil.getUser(player), shop).callEvent()
                )
                .build();
        npcModule.addNpc(npc);
    }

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
        for (var item : shopService.getShop(shopName, LargeShop.class).getItems()) {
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

        ModTransferManager.get().send(
                ModTransferChannel.LARGE_SHOP_OPEN_PREVIEW, player, args.toArray());
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_FULL)
    @SneakyThrows
    public void onRequestFull(@Sender User user, String shopName, String itemName) {
        var json = itemService.getJson(itemName);
        Map<Stats, Double> buffs = json.has("buffs") ?
                GlobalSerializers.fromJson(json.get("buffs"),
                        new TypeToken<Map<Stats, Double>>(){}.getType()) : Map.of();
        var data = shopService.getShop(shopName, LargeShop.class).getItem(itemName);
        var userItems = user.getItems();
        var userLimitedItems = user.getLimitedItemsPurchased();

        ModTransferManager.get().send(ModTransferChannel.LARGE_SHOP_OPEN_FULL, user,
            shopName,
            itemName,
            ItemUtil.getCharacteristics(buffs, true),
            data.getItemPrice(),
            userLimitedItems.getOrDefault(itemName, 0) == data.getLimit(),
            userItems.containsKey(itemName) && userItems.get(itemName) instanceof AbstractShopItem
        );
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_UPDATE_ITEM)
    public void onRequestUpdateItem(@Sender User user, String shopName, String itemName) {
        var userItems = user.getItems();
        var userLimitedItems = user.getLimitedItemsPurchased();
        var data = shopService.getShop(shopName, LargeShop.class).getItem(itemName);

        ModTransferManager.get().send(ModTransferChannel.LARGE_SHOP_UPDATE_ITEM, user,
                shopName,
                itemName,
                userLimitedItems.getOrDefault(itemName, 0) == data.getLimit(),
                userItems.containsKey(itemName) && userItems.get(itemName) instanceof AbstractShopItem
        );
    }

    @GenericEventHandler
    public void onUserBuyItem(UserBuyShopItemEvent<LargeShop> event) {
        var user = event.getGamePlayer();
        var itemName = event.getItemName();
        var userItems = user.getItems();

        if (AbstractShopItem.class.isAssignableFrom(itemService.getItemClass(itemName)) &&
                userItems.containsKey(itemName)) {
            new UserEquipShopItemEvent<>(user, (AbstractShopItem) userItems.get(itemName)).callEvent();
            MessageUtil.sendMessage(user, "beeswarm.shop.playerquipeditem");
            return;
        }

        var userLimitedItems = user.getLimitedItemsPurchased();
        var itemData = event.getShop().getItem(itemName);
        if (userLimitedItems.containsKey(itemName) &&
                userLimitedItems.get(itemName) == itemData.getLimit()) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return;
        }

        var honeyPrice = itemData.getHoneyPrice();
        if (user.getHoney() < honeyPrice) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        var itemPrice = itemData.getItemPrice();
        var isEnoughItems = itemPrice.entrySet().stream()
                .allMatch(e -> {
                    var name = e.getKey();
                    return userItems.containsKey(name) &&
                            userItems.get(name).getAmount() >= e.getValue();
                });
        if (!isEnoughItems) {
            MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughitems");
            return;
        }

        userLimitedItems.merge(itemName, 1, Integer::sum);

        user.setHoney(user.getHoney() - honeyPrice);
        userRepository.changeItemAmount(user, itemPrice, -1);
        var purchasedItem = userRepository.changeItemAmount(user, itemName, 1);

        MessageUtil.sendMessage(user, "beeswarm.singleshop.success");
        log.info("{} bought {}", user.getId(), itemName);

        if (purchasedItem instanceof AbstractShopItem shopItem)
            new UserEquipShopItemEvent<>(user, shopItem).callEvent();
    }

}
