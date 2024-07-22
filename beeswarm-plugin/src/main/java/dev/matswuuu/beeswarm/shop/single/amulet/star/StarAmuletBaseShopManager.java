package dev.matswuuu.beeswarm.shop.single.amulet.star;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.event.user.shop.single.UserBuySingleItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserLoadSingleShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserUpdateSingleShopEvent;
import dev.matswuuu.beeswarm.item.amulet.AmuletService;
import dev.matswuuu.beeswarm.shop.single.SingleShopManager;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class StarAmuletBaseShopManager implements Listener {

    BeeSwarmWorldService beeSwarmWorldService;
    SingleShopManager singleShopManager;
    AmuletService amuletService;

//    @Override
//    public void initialize() {
//        var jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
//        for (var j : jsonObject.get("other").getAsJsonObject().get("staramulet").getAsJsonArray())
//            singleShopManager.addShop(gsonManager.getGson(j, StarAmuletSingleShop.class));
//    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof StarAmuletSingleShop shop)) return;

        var user = event.getGamePlayer();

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

        var user = event.getGamePlayer();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(shop.getHoneyCost())
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuyShopItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof StarAmuletSingleShop shop)) return;

        var user = event.getGamePlayer();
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
