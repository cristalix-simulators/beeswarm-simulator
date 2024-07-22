package dev.matswuuu.beeswarm.shop.single.hiveslot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.event.user.shop.single.UserBuySingleItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserLoadSingleShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserUpdateSingleShopEvent;
import dev.matswuuu.beeswarm.hive.slot.SlotManager;
import dev.matswuuu.beeswarm.shop.single.SingleShopManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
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

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HiveSlotSingleShopManager implements Listener {

    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    SingleShopManager singleShopManager;
    SlotManager slotManager;
//
//    @Override
//    public void initialize() {
//        var jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
//        var json = jsonObject.get("other").getAsJsonObject().get("hiveslotshop");
//
//        singleShopManager.addShop(gsonManager.getGson(json, HiveSlotSingleShop.class));
//    }

    private long getPrice(User user, HiveSlotSingleShop shop) {
        var index = user.getBees().size() - 25;
        var prices = shop.getPrices();

        return index == prices.length ? -1 : prices[index];
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof HiveSlotSingleShop shop)) return;

        var user = event.getGamePlayer();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getLocalizedName())
                .writeItem(shop.getItemStack())
                .writeIntCollection(List.of(1))
                .writeMap(new HashMap<>())
                .writeLong(getPrice(user, shop))
                .send("bss:load_sshop", user);
    }

    @EventHandler
    public void onUserUpdateSingleShop(UserUpdateSingleShopEvent event) {
        if (!(event.getShop() instanceof HiveSlotSingleShop shop)) return;

        var user = event.getGamePlayer();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(getPrice(user, shop))
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof HiveSlotSingleShop shop)) return;

        var user = event.getGamePlayer();
        var bees = user.getBees();
        var amount = bees.size();
        var index = amount - 25;
        if (index == 25) return;

        var price = shop.getPrices()[index];
        if (user.getHoney() < price) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        userRepository.changeHoneyAmount(user, -price);
        createSlot(user, amount);
    }

    public void createSlot(User user, int index) {
        user.getBees().set(index, null);
        slotManager.getSlotData(user, index).send("bss:create_slot", user);
    }

    public HiveSlotSingleShop deserialize(JsonElement json, Type type,
                                          JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var localizedName = jsonObject.get("localizedName").getAsString();
//        var prices = GsonUtility.getGson(jsonObject.get("prices"), long[].class);
//        var location = beeSwarmWorldService.getLocation(name);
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
//        return new HiveSlotSingleShop(name, localizedName, location, itemStack, prices);
        return null;
    }

}
