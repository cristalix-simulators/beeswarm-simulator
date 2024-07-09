package org.matswuuu.shop.single.amulet.moon;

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
import org.matswuuu.item.ItemService;
import org.matswuuu.item.amulet.AmuletService;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;

import java.lang.reflect.Type;
import java.util.List;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class MoonAmuletSingleShopManager implements InitializableManager, JsonDeserializer<MoonAmuletSingleShop> {

    GsonManager gsonManager;
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    ItemService itemService;
    SingleShopManager singleShopManager;
    AmuletService amuletService;

    @Override
    public void initialize() {
        var jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        var json = jsonObject.get("other").getAsJsonObject().get("moonamuletshop");

        singleShopManager.addShop(gsonManager.getGson(json, MoonAmuletSingleShop.class));
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof MoonAmuletSingleShop shop)) return;

        var user = event.getUser();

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

        var user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(0)
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof MoonAmuletSingleShop shop)) return;

        var user = event.getUser();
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

    @Override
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
