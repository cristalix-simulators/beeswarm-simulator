package org.matswuuu.shop.single.item;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemFlag;
import org.matswuuu.event.shop.single.UserBuySingleItemEvent;
import org.matswuuu.event.shop.single.UserLoadSingleShopEvent;
import org.matswuuu.event.shop.single.UserUpdateSingleShopEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.ItemService;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class ItemSingleShopManager implements InitializableManager, JsonDeserializer<ItemSingleShop> {

    GsonManager gsonManager;
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    ItemService itemService;
    SingleShopManager singleShopManager;

    @Override
    public void initialize() {
        var jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        for (var j : jsonObject.get("item").getAsJsonArray())
            singleShopManager.addShop(gsonManager.getGson(j, ItemSingleShop.class));
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof ItemSingleShop shop)) return;

        var user = event.getUser();

        var name = shop.getItemName();
        var item = itemService.getItem(name);
        var nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        var itemStack = Utils.getTexturedItemStack(name);
        var itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(item.getLocalizedName());
        itemStack.setItemMeta(itemMeta);
        itemStack.addItemFlags(ItemFlag.values());

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getLocalizedName())
                .writeItem(itemStack)
                .writeIntCollection(shop.getAmounts())
                .writeMap(shop.getItemCost())
                .writeLong(shop.getHoneyCost())
                .send("bss:load_sshop", user);
    }

    @EventHandler
    public void onUserUpdateSingleShop(UserUpdateSingleShopEvent event) {
        if (!(event.getShop() instanceof ItemSingleShop shop)) return;

        var user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(shop.getHoneyCost())
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof ItemSingleShop shop)) return;

        var user = event.getUser();
        var amount = event.getAmount();
        var honeyCost = shop.getHoneyCost() * amount;
        var itemCost = shop.getItemCost();
        var item = itemService.getItem(shop.getItemName());
        var limit = shop.getLimit();
        var userHoney = user.getHoney();
        var userItems = user.getItems();
        var userLimitedItemsPurchased = user.getLimitedItemsPurchased();

        var itemName = item.getName();
        if (userLimitedItemsPurchased.containsKey(itemName) &&
                (userLimitedItemsPurchased.get(itemName) == limit)) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return;
        }

        if (userHoney < honeyCost) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        for (var entry : itemCost.entrySet()) {
            var i = itemService.getItem(entry.getKey());

            if (!userItems.containsKey(i) || (userItems.get(i) < entry.getValue() * amount)) {
                MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        MessageUtil.sendMessage(user, "beeswarm.singleshop.success");

        if (limit != -1)
            user.getLimitedItemsPurchased().merge(itemName, 1, Integer::sum);

        user.setHoney(userHoney - honeyCost);
        for (var e : itemCost.entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue() * amount);

        userRepository.changeItemAmount(user, item, amount);
    }

    @Override
    public ItemSingleShop deserialize(JsonElement json, Type type,
                                          JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var item = jsonObject.get("item").getAsString();
//        var amounts = GsonUtility.getGson(jsonObject.get("amounts"), int[].class);
//        var honeyCost = jsonObject.has("honeyCost") ? jsonObject.get("honeyCost").getAsLong() : 0;
//        var itemCost = GsonUtility.getItemMap(jsonObject.get("itemCost"));
//        var limit = jsonObject.get("limit").getAsInt();
//        var location = beeSwarmWorldService.getLocation(name);
//        var world = beeSwarmWorldService.getWorldData(location.getWorld());
//
//        return new ItemSingleShop(name, item, location, world.getBeesRequired(), item,
//                amounts, honeyCost, itemCost, limit);
        return null;
    }

}
