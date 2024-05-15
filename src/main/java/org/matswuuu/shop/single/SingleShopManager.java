package org.matswuuu.shop.single;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.shop.base.BaseShop;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.wada.Wada;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@GsonDeserializer(clazz = SingleShop.class, files = {"singleShop"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class SingleShopManager implements InitializableManager, JsonDeserializer<SingleShop> {

    Map<String, SingleShop> shops = new HashMap<>();
    GsonManager gsonManager;
    UserRepository userRepository;
    WorldManager worldManager;
    ItemManager itemManager;

    @Override
    public void initialize() {
        List<SingleShop> gsonList = gsonManager.getGsonList("shop/singleShop.json");
        for (val shop : gsonList)
            shops.put(shop.getName(), shop);

        AdvancedModTransfer.registerUserChannel("bss:single_shop_buy", this::buy);
    }

    private void buy(User user, AdvancedModTransfer data) {
        val shop = shops.get(data.readString());
        val amount = data.readInt();
        val honeyCost = shop.getHoneyCost() * amount;
        val itemCost = shop.getItemCost();
        val userHoney = user.getHoney();
        val userItems = user.getItems();

        if (userHoney < honeyCost) {
            Utils.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        for (val entry : itemCost.entrySet()) {
            val item = itemManager.getItem(entry.getKey());

            if (!userItems.containsKey(item) || (userItems.get(item) < entry.getValue() * amount)) {
                Utils.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        Utils.sendMessage(user, "beeswarm.singleshop.success");

        user.setHoney(userHoney - honeyCost);
        for (val e : itemCost.entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue() * amount);

        userRepository.changeItemAmount(user, shop.getItem(), amount);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        val outData = new AdvancedModTransfer();
        for (val shop : shops.values()) {
            val location = shop.getLocation();

            outData.writeString(worldManager.getWorldData(location.getWorld()).worldName())
                    .writeDouble(location.getX())
                    .writeDouble(location.getY())
                    .writeDouble(location.getZ())
                    .writeString(shop.getName())
                    .writeString(shop.getLocalizedName())
                    .writeItem(shop.getItemStack())
                    .writeIntArray(shop.getAmounts())
                    .writeLong(shop.getHoneyCost())
                    .writeMap(shop.getItemCost());
        }

        outData.send("bss:load_single_shop", player);
    }

    @Override
    public SingleShop deserialize(JsonElement json, Type type,
                                  JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val item = itemManager.getItem(jsonObject.get("item").getAsString());
        val amounts = GsonUtility.getGson(jsonObject.get("amounts"), int[].class);
        val honeyCost = jsonObject.has("honeyCost") ? jsonObject.get("honeyCost").getAsLong() : 0;
        val itemCost = GsonUtility.getItemMap(jsonObject.get("itemCost"));
        val location = worldManager.getLocation(name);

        return new SingleShop(name, localizedName, location, item,
                amounts, honeyCost, itemCost);
    }

}
