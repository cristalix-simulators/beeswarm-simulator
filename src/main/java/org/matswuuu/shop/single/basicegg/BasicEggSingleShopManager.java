package org.matswuuu.shop.single.basicegg;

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
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.world.WorldManager;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.HashMap;

@GsonDeserializer(clazz = BasicEggSingleShop.class, files = {"singleShop"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BasicEggSingleShopManager implements InitializableManager, JsonDeserializer<BasicEggSingleShop> {

    GsonManager gsonManager;
    UserRepository userRepository;
    WorldManager worldManager;
    ItemManager itemManager;
    BeeManager beeManager;
    SingleShopManager singleShopManager;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        val json = jsonObject.get("other").getAsJsonObject().get("basiceggshop");

        singleShopManager.addShop(gsonManager.getGson(json, BasicEggSingleShop.class));
    }

    private long getPrice(User user, BasicEggSingleShop shop) {
        val eggsAmount = user.getItems().get(shop.getItem());
        val beesAmount = beeManager.countBees(user);
        var index = (int) (beesAmount - 1);
        if (eggsAmount != null) index += eggsAmount;
        val prices = shop.getPrices();
        val length = prices.length;

        return index >= length ? prices[length - 1] : prices[index];
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof BasicEggSingleShop shop)) return;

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
        if (!(event.getShop() instanceof BasicEggSingleShop shop)) return;

        val user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(getPrice(user, shop))
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof BasicEggSingleShop shop)) return;

        val user = event.getUser();
        val price = getPrice(user, shop);

        if (user.getHoney() < price) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        userRepository.changeHoneyAmount(user, -price);
        userRepository.changeItemAmount(user, shop.getItem(), 1);
    }

    @Override
    public BasicEggSingleShop deserialize(JsonElement json, Type type,
                                          JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val item = itemManager.getItem(jsonObject.get("item").getAsString());
        val localizedName = item.getLocalizedName();
        val prices = GsonUtility.getGson(jsonObject.get("prices"), long[].class);
        val location = worldManager.getLocation(name);

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        val itemStack = ItemModifier.modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .name(localizedName)
                .addFlags(ItemFlag.values())
                .get();

        return new BasicEggSingleShop(name, localizedName, location, itemStack, prices, item);
    }

}
