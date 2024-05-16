package org.matswuuu.shop.single.hiveslot;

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
import org.matswuuu.event.shop.UserBuyShopItemEvent;
import org.matswuuu.event.shop.UserLoadSingleShopEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.hive.SlotManager;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.HashMap;

@GsonDeserializer(clazz = HiveSlotShop.class, files = {"singleShop"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class HiveSlotShopManager implements InitializableManager, JsonDeserializer<HiveSlotShop> {

    GsonManager gsonManager;
    WorldManager worldManager;
    SingleShopManager singleShopManager;
    SlotManager slotManager;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        val json = jsonObject.get("other").getAsJsonObject().get("hiveslotshop");

        singleShopManager.addShop(gsonManager.getGson(json, HiveSlotShop.class));
    }

    @EventHandler
    public void onUserUpdateSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof HiveSlotShop shop)) return;

        val user = event.getUser();
        val index = user.getBees().size() - 25;
        val prices = shop.getPrices();
        val price = index == prices.length ? -1 : prices[index];

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getLocalizedName())
                .writeItem(shop.getItemStack())
                .writeIntArray(new int[]{1})
                .writeLong(price)
                .writeMap(new HashMap<>())
                .send("bss:load_sshop", user);
    }

    @EventHandler
    public void onUserSingleShopBuy(UserBuyShopItemEvent event) {
        if (!(event.getShop() instanceof HiveSlotShop shop)) return;

        val user = event.getUser();
        val bees = user.getBees();
        val amount = bees.size();

        val price = shop.getPrices()[amount - 25];
        if (user.getHoney() < price) {
            Utils.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        user.changeHoneyAmount(-price);
        createSlot(user, amount);
    }

    public void createSlot(User user, int index) {
        user.getBees().put(index, null);
        slotManager.getSlotData(user, index).send("bss:create_slot", user);
    }

    @Override
    public HiveSlotShop deserialize(JsonElement json, Type type,
                                    JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val prices = GsonUtility.getGson(jsonObject.get("prices"), long[].class);
        val location = worldManager.getLocation(name);

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        val itemStack = ItemModifier.modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .name("hiveslot")
                .addFlags(ItemFlag.values())
                .get();

        return new HiveSlotShop(name, localizedName, location, itemStack, prices);
    }

}
