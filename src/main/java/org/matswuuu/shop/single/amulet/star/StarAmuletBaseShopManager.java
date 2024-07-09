package org.matswuuu.shop.single.amulet.star;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.shop.single.UserBuySingleItemEvent;
import org.matswuuu.event.shop.single.UserLoadSingleShopEvent;
import org.matswuuu.event.shop.single.UserUpdateSingleShopEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.amulet.AmuletService;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class StarAmuletBaseShopManager implements InitializableManager, JsonDeserializer<StarAmuletSingleShop> {

    GsonManager gsonManager;
    BeeSwarmWorldService beeSwarmWorldService;
    SingleShopManager singleShopManager;
    AmuletService amuletService;

    @Override
    public void initialize() {
        var jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        for (var j : jsonObject.get("other").getAsJsonObject().get("staramulet").getAsJsonArray())
            singleShopManager.addShop(gsonManager.getGson(j, StarAmuletSingleShop.class));
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof StarAmuletSingleShop shop)) return;

        var user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getLocalizedName())
                .writeItem(shop.getItemStack())
                .writeIntCollection(List.of(1))
                .writeMap(new HashMap<>())
                .writeLong(shop.getHoneyCost())
                .send("bss:load_sshop", user);
    }

    @EventHandler
    public void onUserUpdateSingleShop(UserUpdateSingleShopEvent event) {
        if (!(event.getShop() instanceof StarAmuletSingleShop shop)) return;

        var user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(shop.getHoneyCost())
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuyShopItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof StarAmuletSingleShop shop)) return;

        var user = event.getUser();
        var userHoney = user.getHoney();
        var honeyCost = shop.getHoneyCost();

        if (userHoney < honeyCost) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        var amount = user.getBees().stream()
                .filter(b -> Objects.nonNull(b) && b.isGifted())
                .count();
        var required = shop.getGiftedRequired();

        if (amount < required) {
            MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughgiftedbees", amount, required);
            return;
        }

        amuletService.createAmulet(shop.getAmulet(), user);

        user.setHoney(userHoney - honeyCost);
    }

    @Override
    public StarAmuletSingleShop deserialize(JsonElement json, Type type,
                                            JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var localizedName = jsonObject.get("localizedName").getAsString();
//        var amulet = jsonObject.get("amulet").getAsString();
//        var honeyCost = jsonObject.get("honeyCost").getAsLong();
//        var giftedRequired = jsonObject.get("giftedRequired").getAsInt();
//        var location = beeSwarmWorldService.getLocation(name);
//        var world = beeSwarmWorldService.getWorldData(location.getWorld());
//
//        var nbt = new NBTTagCompound();
//        nbt.setString("beeswarm", name);
//
//        var itemStack = ItemModifier.modifier(new ItemStack(Material.CLAY_BALL))
//                .nbt(nbt)
//                .name(localizedName)
//                .addFlags(ItemFlag.values())
//                .get();
//
//        return new StarAmuletSingleShop(name, localizedName, location, itemStack, world.getBeesRequired(),
//                amulet, honeyCost, giftedRequired);
        return null;
    }

}
