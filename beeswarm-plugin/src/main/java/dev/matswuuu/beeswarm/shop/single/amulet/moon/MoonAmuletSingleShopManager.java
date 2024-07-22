package dev.matswuuu.beeswarm.shop.single.amulet.moon;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.event.user.shop.single.UserBuySingleItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserLoadSingleShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserUpdateSingleShopEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.amulet.AmuletService;
import dev.matswuuu.beeswarm.shop.single.SingleShopManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.GsonUtility;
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
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class MoonAmuletSingleShopManager implements Listener {

    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    ItemService itemService;
    SingleShopManager singleShopManager;
    AmuletService amuletService;

    public void initialize() {
        var jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        var json = jsonObject.get("other").getAsJsonObject().get("moonamuletshop");

//        singleShopManager.addShop(gsonManager.getGson(json, MoonAmuletSingleShop.class));
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof MoonAmuletSingleShop shop)) return;

        var user = event.getGamePlayer();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getLocalizedName())
                .writeItem(shop.getItemStack())
                .writeIntCollection(List.of(1))
                .writeMap(shop.getItemCost())
                .writeLong(0)
                .send("bss:load_sshop", user);
    }

    @EventHandler
    public void onUserUpdateSingleShop(UserUpdateSingleShopEvent event) {
        if (!(event.getShop() instanceof MoonAmuletSingleShop shop)) return;

        var user = event.getGamePlayer();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(0)
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof MoonAmuletSingleShop shop)) return;

        var user = event.getGamePlayer();
        var itemCost = shop.getItemCost();
        var userItems = user.getItems();

        for (var entry : itemCost.entrySet()) {
            var item = itemService.getItem(entry.getKey());

            if (!userItems.containsKey(item) || (userItems.get(item) < entry.getValue())) {
                MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        for (var e : itemCost.entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue());

        amuletService.createAmulet(shop.getAmulet(), user);
    }

    public MoonAmuletSingleShop deserialize(JsonElement json, Type type,
                                            JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var localizedName = jsonObject.get("localizedName").getAsString();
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
//        return new MoonAmuletSingleShop(name, localizedName, location, itemStack, world.getBeesRequired());
        return null;
    }

}
