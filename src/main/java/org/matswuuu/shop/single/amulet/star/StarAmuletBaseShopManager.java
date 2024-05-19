package org.matswuuu.shop.single.amulet.star;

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
import org.matswuuu.item.amulet.AmuletManager;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.world.WorldManager;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Objects;

@GsonDeserializer(clazz = StarAmuletSingleShop.class, files = {"singleShop"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class StarAmuletBaseShopManager implements InitializableManager, JsonDeserializer<StarAmuletSingleShop> {

    GsonManager gsonManager;
    WorldManager worldManager;
    SingleShopManager singleShopManager;
    AmuletManager amuletManager;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        for (val j : jsonObject.get("other").getAsJsonObject().get("staramulet").getAsJsonArray())
            singleShopManager.addShop(gsonManager.getGson(j, StarAmuletSingleShop.class));
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof StarAmuletSingleShop shop)) return;

        val user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getLocalizedName())
                .writeItem(shop.getItemStack())
                .writeIntArray(new int[]{1})
                .writeMap(new HashMap<>())
                .writeLong(shop.getHoneyCost())
                .send("bss:load_sshop", user);
    }

    @EventHandler
    public void onUserUpdateSingleShop(UserUpdateSingleShopEvent event) {
        if (!(event.getShop() instanceof StarAmuletSingleShop shop)) return;

        val user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(shop.getHoneyCost())
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuyShopItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof StarAmuletSingleShop shop)) return;

        val user = event.getUser();
        val userHoney = user.getHoney();
        val honeyCost = shop.getHoneyCost();

        if (userHoney < honeyCost) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        val amount = user.getBees().values().stream()
                .filter(b -> Objects.nonNull(b) && b.isGifted())
                .count();
        val required = shop.getGiftedRequired();

        if (amount < required) {
            MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughgiftedbees", amount, required);
            return;
        }

        amuletManager.createAmulet(shop.getAmulet(), user);

        user.setHoney(userHoney - honeyCost);
    }

    @Override
    public StarAmuletSingleShop deserialize(JsonElement json, Type type,
                                            JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val amulet = jsonObject.get("amulet").getAsString();
        val honeyCost = jsonObject.get("honeyCost").getAsLong();
        val giftedRequired = jsonObject.get("giftedRequired").getAsInt();
        val location = worldManager.getLocation(name);
        val world = worldManager.getWorldData(location.getWorld());

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        val itemStack = ItemModifier.modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .name(localizedName)
                .addFlags(ItemFlag.values())
                .get();

        return new StarAmuletSingleShop(name, localizedName, location, itemStack, world.beesRequired(),
                amulet, honeyCost, giftedRequired);
    }

}
