package org.matswuuu.shop.single.amulet.moon;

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
import org.matswuuu.item.ItemService;
import org.matswuuu.item.amulet.AmuletManager;
import org.matswuuu.shop.single.SingleShopManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class MoonAmuletSingleShopManager implements InitializableManager, JsonDeserializer<MoonAmuletSingleShop> {

    GsonManager gsonManager;
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    ItemService itemService;
    SingleShopManager singleShopManager;
    AmuletManager amuletManager;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("shop/singleShop.json");
        val json = jsonObject.get("other").getAsJsonObject().get("moonamuletshop");

        singleShopManager.addShop(gsonManager.getGson(json, MoonAmuletSingleShop.class));
    }

    @EventHandler
    public void onUserLoadSingleShop(UserLoadSingleShopEvent event) {
        if (!(event.getShop() instanceof MoonAmuletSingleShop shop)) return;

        val user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getLocalizedName())
                .writeItem(shop.getItemStack())
                .writeIntArray(new int[]{1})
                .writeMap(shop.getItemCost())
                .writeLong(0)
                .send("bss:load_sshop", user);
    }

    @EventHandler
    public void onUserUpdateSingleShop(UserUpdateSingleShopEvent event) {
        if (!(event.getShop() instanceof MoonAmuletSingleShop shop)) return;

        val user = event.getUser();

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .writeLong(0)
                .send("bss:update_sshop", user);
    }

    @EventHandler
    public void onUserBuySingleItem(UserBuySingleItemEvent event) {
        if (!(event.getShop() instanceof MoonAmuletSingleShop shop)) return;

        val user = event.getUser();
        val itemCost = shop.getItemCost();
        val userItems = user.getItems();

        for (val entry : itemCost.entrySet()) {
            val item = itemService.getItem(entry.getKey());

            if (!userItems.containsKey(item) || (userItems.get(item) < entry.getValue())) {
                MessageUtil.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        for (val e : itemCost.entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue());

        amuletManager.createAmulet(shop.getAmulet(), user);
    }

    @Override
    public MoonAmuletSingleShop deserialize(JsonElement json, Type type,
                                            JsonDeserializationContext context) {
//        val jsonObject = json.getAsJsonObject();
//
//        val name = jsonObject.get("name").getAsString();
//        val localizedName = jsonObject.get("localizedName").getAsString();
//        val location = beeSwarmWorldService.getLocation(name);
//        val world = beeSwarmWorldService.getWorldData(location.getWorld());
//
//        val nbt = new NBTTagCompound();
//        nbt.setString("beeswarm", name);
//
//        val itemStack = ItemModifier.modifier(new ItemStack(Material.CLAY_BALL))
//                .nbt(nbt)
//                .name(localizedName)
//                .addFlags(ItemFlag.values())
//                .get();
//
//        return new MoonAmuletSingleShop(name, localizedName, location, itemStack, world.getBeesRequired());
        return null;
    }

}
