package org.matswuuu.shop.base;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.guide.GuideManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.User;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.Wada;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BaseShopManager implements InitializableManager, JsonDeserializer<BaseShop> {

    Map<String, BaseShop> shops = new HashMap<>();
    GsonManager gsonManager;
    UserRepository userRepository;
    WorldManager worldManager;
    ItemManager itemManager;
    BeeManager beeManager;
    GuideManager guideManager;

    @Override
    public void initialize() {
        List<BaseShop> gsonList = gsonManager.getGsonList("shop/shop.json", BaseShop.class);
        for (val shop : gsonList) {
            val shopName = shop.getName();
            val items = itemManager.getItems(AbstractShopItem.class).stream()
                    .filter(i -> i.getShop().equals(shopName))
                    .collect(Collectors.toList());

            val baseShopItemsData = itemManager.sortItems(items).stream()
                    .map(AbstractShopItem::getBaseShopItemData).toList();
            shop.getItems().addAll(baseShopItemsData);
            shops.put(shopName, shop);
        }

        AdvancedModTransfer.registerUserChannel("bss:shop_buy", this::buy);
        AdvancedModTransfer.registerPlayerChannel("bss:request_preview", this::openPreview);
        AdvancedModTransfer.registerUserChannel("bss:request_item", this::open);
        AdvancedModTransfer.registerUserChannel("bss:request_upd_item", this::updateItem);
    }

    private void preOpen(BaseShop shop, Player player) {
        guideManager.sendNextPath(player, 4);

        User user = player.getBungeePlayer();
        if (beeManager.countBees(user) < shop.getBeesRequired()) return;

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .send("bss:shop_pre_open", player);
    }

    private void openPreview(Player player, AdvancedModTransfer data) {
        val name = data.readString();
        val shop = shops.get(name);

        val outData = new AdvancedModTransfer().writeString(shop.getName());

        for (val baseShopItemData : shop.getItems()) {
            val item = itemManager.getItem(baseShopItemData.item());
            val localizedName = item.getLocalizedName();
            outData.writeInt(shop.getItems().indexOf(baseShopItemData))
                    .writeString(localizedName)
                    .writeLong(baseShopItemData.price());

            var itemStack = baseShopItemData.itemStack();
            if (itemStack == null) {
                itemStack = Utils.getTexturedItemStack(name);
                itemStack.setType(Material.CLAY_BALL);
                itemStack.addItemFlags(ItemFlag.values());

                val itemMeta = itemStack.getItemMeta();
                itemMeta.setDisplayName(localizedName);
                itemStack.setItemMeta(itemMeta);

                outData.writeItem(itemStack);
            } else
                outData.writeItem(baseShopItemData.itemStack());
        }

        outData.send("bss:shop_preview_open", player);
    }

    private void open(User user, AdvancedModTransfer data) {
        val name = data.readString();
        val itemIndex = data.readInt();
        val childIndex = data.readInt();

        val shop = shops.get(name);
        val baseShopItemData = shop.getItems().get(itemIndex);
        val item = itemManager.getItem(baseShopItemData.item());
        val itemName = item.getName();
        val limitedItemsPurchased = user.getLimitedItemsPurchased();
        val canPurchase = limitedItemsPurchased.containsKey(itemName) &&
                limitedItemsPurchased.get(itemName) == baseShopItemData.limit();

        val outData = new AdvancedModTransfer()
                .writeString(name)
                .writeInt(childIndex)
                .writeString(item.getDescription())
                .writeBoolean(canPurchase);

        for (val e : baseShopItemData.shopCost().entrySet())
            outData.writeString(e.getKey())
                    .writeInt(e.getValue());

        outData.send("bss:shop_open_item", user);
    }

    private void updateItem(User user, AdvancedModTransfer data) {
        val name = data.readString();
        val itemIndex = data.readInt();
        val childIndex = data.readInt();

        val shop = shops.get(name);
        val baseShopItemData = shop.getItems().get(itemIndex);
        val itemName = itemManager.getItem(baseShopItemData.item()).getName();
        val limitedItemsPurchased = user.getLimitedItemsPurchased();
        val canPurchase = limitedItemsPurchased.containsKey(itemName) &&
                limitedItemsPurchased.get(itemName) == baseShopItemData.limit();

        new AdvancedModTransfer()
                .writeString(name)
                .writeInt(childIndex)
                .writeBoolean(canPurchase)
                .send("bss:shop_update_item", user);
    }

    public void buy(User user, AdvancedModTransfer data) {
        val name = data.readString();
        val shop = shops.get(name);
        val index = data.readInt();
        val baseShopData = shop.getItems().get(index);
        val limit = baseShopData.limit();
        val price = baseShopData.price();
        val item = itemManager.getItem(baseShopData.item());
        val itemName = item.getName();
        val shopCost = baseShopData.shopCost();
        val userItems = user.getItems();
        val userLimitedItemsPurchased = user.getLimitedItemsPurchased();

        if (userLimitedItemsPurchased.containsKey(itemName) &&
                userLimitedItemsPurchased.get(itemName) == limit) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return;
        }

        if (userItems.containsKey(item) && item instanceof AbstractShopItem shopItem) {
            new UserEquipShopItemEvent(user, shopItem).callEvent();

            MessageUtil.sendMessage(user, "beeswarm.shop.playerquipeditem");
            return;
        }

        if (user.getHoney() < price) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        for (val entry : shopCost.entrySet()) {
            val i = itemManager.getItem(entry.getKey());
            val amount = entry.getValue();

            if (!userItems.containsKey(i) || (userItems.get(i) < amount)) {
                MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        if (limit != -1)
            userLimitedItemsPurchased.merge(itemName, 1, Integer::sum);

        MessageUtil.sendMessage(user, "beeswarm.singleshop.success");

        user.setHoney(user.getHoney() - price);
        for (val e : shopCost.entrySet())
            userRepository.changeItemAmount(user, itemManager.getItem(e.getKey()), e.getValue());

        userRepository.changeItemAmount(user, item, 1);

        log.info("{}({}) bought {}",
                user.getPlayer().getName(), user.getUuid(), item.getName());

        if (item instanceof AbstractShopItem shopItem)
            new UserEquipShopItemEvent(user, shopItem).callEvent();
    }

    @Override
    public BaseShop deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val uuid = UUID.fromString(jsonObject.get("uuid").getAsString());
        val location = worldManager.getLocation(name);
        val beesRequired = worldManager.getWorldData(location.getWorld()).beesRequired();

        val shop = new BaseShop(name, localizedName, beesRequired);

        if (jsonObject.has("items")) {
            val items = shop.getItems();
            for (val j : jsonObject.get("items").getAsJsonArray()) {
                val obj = j.getAsJsonObject();
                val item = obj.get("name").getAsString();
                val price = obj.has("price") ? jsonObject.get("price").getAsLong() : 0;
                val shopCost = GsonUtility.getItemMap(obj.get("shopCost"));
                val limit = obj.get("limit").getAsInt();

                items.add(new BaseShopItemData(item, null, price, shopCost, limit));
            }
        }

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .skinFromUrl("https://pw.cristalix.gg/data/technical/kostyl_get_skin?uuid=" + uuid)
                .name("beeswarm.npc.seller.name")
                .location(location)
                .onPlayerRightClick(p -> preOpen(shop, p))
                .build();
        npcModule.addNpc(npc);

        return shop;
    }

}
