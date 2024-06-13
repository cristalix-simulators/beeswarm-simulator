package org.matswuuu.shop.single.item;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.event.shop.single.UserBuySingleItemEvent;
import org.matswuuu.event.shop.single.UserLoadSingleShopEvent;
import org.matswuuu.event.shop.single.UserUpdateSingleShopEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class ItemSingleShopManager implements InitializableManager, JsonDeserializer<ItemSingleShop> {

    GsonManager gsonManager;
    WorldManager worldManager;
    UserRepository userRepository;
    ItemManager itemManager;
    SingleShopManager singleShopManager;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        for (val j : jsonObject.get("item").getAsJsonArray())
            singleShopManager.addShop(gsonManager.getGson(j, ItemSingleShop.class));
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof ItemSingleShop shop)) return;

        val user = event.getUser();

        val name = shop.getItemName();
        val item = itemManager.getItem(name);
        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        val itemStack = Utils.getTexturedItemStack(name);
        val itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(item.getLocalizedName());
        itemStack.setItemMeta(itemMeta);
        itemStack.addItemFlags(ItemFlag.values());

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getLocalizedName())
                .writeItem(itemStack)
                .writeIntArray(shop.getAmounts())
                .writeMap(shop.getItemCost())
                .writeLong(shop.getHoneyCost())
                .send("bss:load_sshop", user);
    }

    @EventHandler
    public void onUserUpdateSingleShop(UserUpdateSingleShopEvent event) {
        if (!(event.getShop() instanceof ItemSingleShop shop)) return;

        val user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(shop.getHoneyCost())
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof ItemSingleShop shop)) return;

        val user = event.getUser();
        val amount = event.getAmount();
        val honeyCost = shop.getHoneyCost() * amount;
        val itemCost = shop.getItemCost();
        val item = itemManager.getItem(shop.getItemName());
        val limit = shop.getLimit();
        val userHoney = user.getHoney();
        val userItems = user.getItems();
        val userLimitedItemsPurchased = user.getLimitedItemsPurchased();

        val itemName = item.getName();
        if (userLimitedItemsPurchased.containsKey(itemName) &&
                (userLimitedItemsPurchased.get(itemName) == limit)) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return;
        }

        if (userHoney < honeyCost) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        for (val entry : itemCost.entrySet()) {
            val i = itemManager.getItem(entry.getKey());

            if (!userItems.containsKey(i) || (userItems.get(i) < entry.getValue() * amount)) {
                MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        MessageUtil.sendMessage(user, "beeswarm.singleshop.success");

        if (limit != -1)
            user.getLimitedItemsPurchased().merge(itemName, 1, Integer::sum);

        user.setHoney(userHoney - honeyCost);
        for (val e : itemCost.entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue() * amount);

        userRepository.changeItemAmount(user, item, amount);
    }

    @Override
    public ItemSingleShop deserialize(JsonElement json, Type type,
                                          JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val item = jsonObject.get("item").getAsString();
        val amounts = GsonUtility.getGson(jsonObject.get("amounts"), int[].class);
        val honeyCost = jsonObject.has("honeyCost") ? jsonObject.get("honeyCost").getAsLong() : 0;
        val itemCost = GsonUtility.getItemMap(jsonObject.get("itemCost"));
        val limit = jsonObject.get("limit").getAsInt();
        val location = worldManager.getLocation(name);
        val world = worldManager.getWorldData(location.getWorld());

        return new ItemSingleShop(name, item, location, world.beesRequired(), item,
                amounts, honeyCost, itemCost, limit);
    }

}
