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
import org.matswuuu.event.shop.single.UserBuySingleItemEvent;
import org.matswuuu.event.shop.single.UserLoadSingleShopEvent;
import org.matswuuu.event.shop.single.UserUpdateSingleShopEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.hive.SlotManager;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.HashMap;

@GsonDeserializer(clazz = HiveSlotSingleShop.class, files = {"singleShop"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class HiveSlotSingleShopManager implements InitializableManager, JsonDeserializer<HiveSlotSingleShop> {

    GsonManager gsonManager;
    WorldManager worldManager;
    UserRepository userRepository;
    SingleShopManager singleShopManager;
    SlotManager slotManager;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        val json = jsonObject.get("other").getAsJsonObject().get("hiveslotshop");

        singleShopManager.addShop(gsonManager.getGson(json, HiveSlotSingleShop.class));
    }

    private long getPrice(User user, HiveSlotSingleShop shop) {
        val index = user.getBees().size() - 25;
        val prices = shop.getPrices();

        return index == prices.length ? -1 : prices[index];
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof HiveSlotSingleShop shop)) return;

        val user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getLocalizedName())
                .writeItem(shop.getItemStack())
                .writeIntArray(new int[]{1})
                .writeMap(new HashMap<>())
                .writeLong(getPrice(user, shop))
                .send("bss:load_sshop", user);
    }

    @EventHandler
    public void onUserUpdateSingleShop(UserUpdateSingleShopEvent event) {
        if (!(event.getShop() instanceof HiveSlotSingleShop shop)) return;

        val user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(getPrice(user, shop))
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof HiveSlotSingleShop shop)) return;

        val user = event.getUser();
        val bees = user.getBees();
        val amount = bees.size();
        val index = amount - 25;
        if (index == 25) return;

        val price = shop.getPrices()[index];
        if (user.getHoney() < price) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        userRepository.changeHoneyAmount(user, -price);
        createSlot(user, amount);
    }

    public void createSlot(User user, int index) {
        user.getBees().put(index, null);
        slotManager.getSlotData(user, index).send("bss:create_slot", user);
    }

    @Override
    public HiveSlotSingleShop deserialize(JsonElement json, Type type,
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
                .name(localizedName)
                .addFlags(ItemFlag.values())
                .get();

        return new HiveSlotSingleShop(name, localizedName, location, itemStack, prices);
    }

}
