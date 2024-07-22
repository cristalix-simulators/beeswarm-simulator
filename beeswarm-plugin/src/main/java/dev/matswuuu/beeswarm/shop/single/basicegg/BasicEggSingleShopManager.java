package dev.matswuuu.beeswarm.shop.single.basicegg;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.event.user.shop.single.UserBuySingleItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserLoadSingleShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserUpdateSingleShopEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.ItemService;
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
public class BasicEggSingleShopManager implements Listener {

    UserRepository userRepository;
    BeeSwarmWorldService beeSwarmWorldService;
    ItemService itemService;
    BeeService beeService;
    SingleShopManager singleShopManager;

//    @Override
//    public void initialize() {
//        var jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
//        var json = jsonObject.get("other").getAsJsonObject().get("basiceggshop");
//
//        singleShopManager.addShop(gsonManager.getGson(json, BasicEggSingleShop.class));
//    }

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
        if (!(event.getShop() instanceof BasicEggSingleShop shop)) return;

        var user = event.getGamePlayer();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(getPrice(user, shop))
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof BasicEggSingleShop shop)) return;

        var user = event.getGamePlayer();
        var price = getPrice(user, shop);

        if (user.getHoney() < price) {
            MessageUtil.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        userRepository.changeHoneyAmount(user, -price);
        userRepository.changeItemAmount(user, shop.getItem(), 1);
    }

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
