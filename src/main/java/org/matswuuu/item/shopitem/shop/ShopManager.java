package org.matswuuu.item.shopitem.shop;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.item.shopitem.ShopItemManager;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.npc.Npc;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ShopManager {
    WorldsManager worldsManager;
    UserManager userManager;
    ShopItemManager shopItemManager;
    Map<String, Shop> shops = new HashMap<>();

    @Inject
    public ShopManager(WorldsManager worldsManager, UserManager userManager,
                       ShopItemManager shopItemManager) {
        this.worldsManager = worldsManager;
        this.userManager = userManager;
        this.shopItemManager = shopItemManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"/shopitem/shop/shop.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new Gson();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val shop = gson.fromJson(l, Shop.class);
                createNpc(shop);

                shops.put(shop.getName(), shop);
            }
        } catch (IOException ignore) {}

        ModTransfer.registerChannel("bss:shop_scroll", (p, data) ->
                scroll(getShop(data.readString()), p, data.readInt()));
        ModTransfer.registerChannel("bss:shop_buy", (p, data) ->
                buy(getShop(data.readString()), p, data.readInt()));
    }

    private void createNpc(Shop shop) {
        val loc = shop.getLoc();
        val npcModule = Wada.get().getNpcModule();

        npcModule.createGlobalNpc(
                new Location(shop.getWorld().getWorld(), loc[0], loc[1], loc[2]),
                "Продавец",
                "https://pw.cristalix.gg/data/technical/kostyl_get_skin?uuid=" + shop.getUuid(),
                Npc.SkinType.DEFAULT,
                true,
                (p) -> open(shop, p, 0)
        );
    }

    public Shop getShop(String name) {
        return shops.get(name);
    }

    public void open(Shop shop, Player player, int index) {
        val user = userManager.getUser(player);
        val items = shop.getItems();
        val item = items.get(index);

        player.teleport(item.getLocation());

        val buttonName = user.getItems().containsKey(item) ? "Экипироовать" : "Купить";
        val data = new ModTransfer()
                .writeString(shop.getName())
                .writeString(buttonName)
                .writeInt(index)
                .writeString(item.getName())
                .writeString(item.getDescription())
                .writeString(Utils.format(item.getPrice()));

        val stats = new StringBuilder();
        for (val entry : item.getStats().entrySet()) {
            stats.append("§7")
                    .append(entry.getKey().getName())
                    .append(" §c")
                    .append(entry.getValue() * 100)
                    .append("%\n");
        }
        data.writeString(stats.toString());

        item.getShopCost().forEach((k, v) -> {
            data.writeString(k.getName());
            data.writeInt(v);
        });

        data.send("bss:shop_open", player);
    }

    public void scroll(Shop shop, Player player, int index) {
        val items = shop.getItems();

        val size = items.size();
        if (index == size) open(shop, player, 0);
        else if (index < 0) open(shop, player, size - 1);
        else open(shop, player, index);
    }

    public void buy(Shop shop, Player player, int index) {
        val items = shop.getItems();

        shopItemManager.buy(player, items.get(index));
    }


    public class Deserializer implements JsonDeserializer<Shop> {
        @Override
        public Shop deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val world = worldsManager.getLocationWorld(
                    jsonObject.get("description").getAsString());
            int[] loc = context.deserialize(
                    jsonObject.get("loc").getAsJsonArray(), int[].class);
            val uuid = UUID.fromString(
                    jsonObject.get("uuid").getAsString());

            return new Shop(name, localizedName, world, loc, uuid);
        }
    }
}
