package org.matswuuu.shop.single.basicegg;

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
import org.bukkit.event.EventHandler;
import org.matswuuu.event.shop.single.UserBuySingleItemEvent;
import org.matswuuu.event.shop.single.UserLoadSingleShopEvent;
import org.matswuuu.event.shop.single.UserUpdateSingleShopEvent;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.ItemService;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BasicEggSingleShopManager implements InitializableManager, JsonDeserializer<BasicEggSingleShop> {

    GsonManager gsonManager;
    UserRepository userRepository;
    BeeSwarmWorldService beeSwarmWorldService;
    ItemService itemService;
    BeeService beeService;
    SingleShopManager singleShopManager;

    @Override
    public void initialize() {
        var jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        var json = jsonObject.get("other").getAsJsonObject().get("basiceggshop");

        singleShopManager.addShop(gsonManager.getGson(json, BasicEggSingleShop.class));
    }

    private long getPrice(User user, BasicEggSingleShop shop) {
        var eggsAmount = user.getItems().get(shop.getItem());
        var beesAmount = beeService.countBees(user);
        var index = (int) (beesAmount - 1);
        if (eggsAmount != null) index += eggsAmount;
        var prices = shop.getPrices();
        var length = prices.length;

        return index >= length ? prices[length - 1] : prices[index];
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof BasicEggSingleShop shop)) return;

        var user = event.getUser();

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
        if (!(event.getShop() instanceof BasicEggSingleShop shop)) return;

        var user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(getPrice(user, shop))
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof BasicEggSingleShop shop)) return;

        var user = event.getUser();
        var price = getPrice(user, shop);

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
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var item = itemService.getItem(jsonObject.get("item").getAsString());
//        var localizedName = item.getLocalizedName();
//        var prices = GsonUtility.getGson(jsonObject.get("prices"), long[].class);
//        var location = beeSwarmWorldService.getLocation(name);
//
//        var nbt = new NBTTagCompound();
//        nbt.setString("beeswarm", name);
//
//        var itemStack = Utils.getTexturedItemStack(item.getName());
//        var itemMeta = itemStack.getItemMeta();
//        itemMeta.setDisplayName(localizedName);
//        itemStack.setItemMeta(itemMeta);
//        itemStack.addItemFlags(ItemFlag.values());
//
//        return new BasicEggSingleShop(name, localizedName, location, itemStack, prices, item);
        return null;
    }

}
