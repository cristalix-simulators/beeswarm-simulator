package dev.matswuuu.beeswarm.shop.large;

import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.item.shopitem.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.item.shopitem.tool.Tool;
import dev.matswuuu.beeswarm.shop.ShopManager;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.*;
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
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.display.messages.Mod;
import ru.cristalix.wada.Wada;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class LargeShopManager implements ShopManager<LargeShop>, Listener {

    GameWorldService gameWorldService;
    ItemService itemService;
    ShopService shopService;

    @Override
    public void setupShop(LargeShop shop) {
        var npcModule = Wada.get().getFlexibleNPCManager();
        var npc = npcModule.npcBuilder()
                .skinFromUrl(Utils.getPngStorageUrl("entity/other/shop-skin"))
                .name(I18N.BEESWARM_NPC_SELLER_NAME)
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

        if (ObjectUtils.countNotNull(user.getBees()) >= shop.getBeesRequired()) {
            new PlayerStartNextGuideStageEvent(user.getPlayer(), 4).callEvent();
            ModTransferManager.get().send(
                    ModTransferChannel.LARGE_SHOP_PRE_OPEN, user, shop.getName());
        }
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_PREVIEW)
    public void onRequestPreview(@Sender Player player, String shopName) {
        var args = new ArrayList<>();

        args.add(shopName);
        for (var item : shopService.getShop(shopName, LargeShop.class).getItems()) {
            var itemName = item.getItemName();
            var json = itemService.getJson(itemName);
            var itemClass = itemService.getItemClass(itemName);

            Equipment part;
            if (itemClass == Tool.class) part = Equipment.TOOL;
            else if (itemClass == Sprinkler.class) part = Equipment.SPRINKLER;
            else part = Equipment.valueOf(json.get("part").getAsString());

            var localizedName = json.has("localizedName") ?
                    json.get("localizedName").getAsString() : itemName;

            Collections.addAll(args,
                    itemName,
                    ItemUtil.getInventoryLocalizedName(localizedName),
                    part.toString().toLowerCase()
            );
        }

        ModTransferManager.get().send(
                ModTransferChannel.LARGE_SHOP_OPEN_PREVIEW, player, args.toArray());
    }

    @MessageHandler(ModTransferChannel.LARGE_SHOP_REQUEST_UPDATE)
    public void onRequestUpdate(@Sender User user, String shopName) {
        var equipment = user.getEquipment();
        var shop = shopService.getShop(shopName, LargeShop.class);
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
        Map<Stats, Float> buffs = json.has("buffs") ?
                GlobalSerializers.fromJson(json.get("buffs"),
                        new TypeToken<Map<Stats, Float>>(){}.getType()) : Map.of();
        var itemData = shopService.getShop(shopName, LargeShop.class).getItem(itemName);
        var userItems = user.getItems();
        var userLimitedItems = user.getLimitedItemsPurchased();
        var alreadyEquipped = user.getEquipment().values().stream()
                        .anyMatch(item -> item.getName().equals(itemName));

        ModTransferManager.get().send(ModTransferChannel.LARGE_SHOP_OPEN_FULL, user,
            shopName,
            itemName,
            itemData.getHoneyPrice(),
            ItemUtil.getCharacteristics(buffs, true),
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
        var itemData = shopService.getShop(shopName, LargeShop.class).getItem(itemName);

        ModTransferManager.get().send(ModTransferChannel.SHOP_UPDATE_ITEM, user,
                shopName,
                itemName,
                userLimitedItems.getOrDefault(itemName, 0L) == itemData.getLimit(),
                userItems.containsKey(itemName) && userItems.get(itemName) instanceof AbstractShopItem
        );
    }

}
