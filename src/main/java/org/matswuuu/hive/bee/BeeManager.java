package org.matswuuu.hive.bee;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.inject.Inject;
import lombok.*;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.shop.Shop;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;
import java.util.stream.Collectors;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

//@Manager
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BeeManager {
    private static final TreeMap<Long, Integer> LEVEL_BOND = new TreeMap<>() {{
        put(10L, 2);
        put(50L, 3);
        put(250L, 4);
        put(1_000L, 5);
        put(5_000L, 6);
        put(20_000L, 7);
        put(80_000L, 8);
        put(350_000L, 9);
        put(800_000L, 10);
    }};

    UserManager userManager;
    ItemManager itemManager;
    FieldManager fieldManager;

    public Bee createBee(UUID uuid, JsonElement json, User user) {
        val bee = GsonUtility.getGson(json, Bee.class);
        bee.setUuid(uuid);

        user.getBees().put(uuid, bee);
        createEntity(bee, user.getPlayer());

        return bee;
    }

    public Bee getBee(Player player, UUID uuid) {
        User user = player.getBungeePlayer();
        return user.getBees().get(uuid);
    }

    private void createEntity(Bee bee, Player player) {
        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", bee.getName());
        val texture = ItemModifier
                .modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .get();

        val data = new ModTransfer()
                .writeUUID(bee.getUuid())
                .writeItem(texture);

        data.send("bss:create_bee", player);
    }

    public void feed(Bee bee, Treat treat, int amount) {
        val favoriteTreats = bee.getColor().getFavoriteTreats();

        long bond = favoriteTreats.contains(treat.getName()) ? 50 : treat.getBond();
        increaseBond(bee, bond * amount);
    }

    public void increaseBond(Bee bee, long b) {
        bee.setBond(bee.getBond() + b);
        val bond = bee.getBond();
        val entry = LEVEL_BOND.floorEntry(bond);

        if (entry.getKey() <= bond) {
            int gatherAmount = bee.getGatherAmount();
            int productionAmount = bee.getProductionAmount();

            bee.setGatherAmount(gatherAmount - gatherAmount * bee.getLevel());
            bee.setGatherAmount(productionAmount - productionAmount * bee.getLevel());

            bee.setGatherAmount((int) (gatherAmount + gatherAmount * 0.1));
            bee.setProductionAmount((int) (productionAmount + productionAmount * 0.1));
            bee.setLevel(entry.getValue());
        }
    }

    public void gather(Bee bee, FlowerBlock fb, Player player) {
        val user = userManager.getUser(player);
        val pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN);
        fieldManager.addPollen(player, fb, pollen);
    }

    public long produce(Player player, Bee bee) {
        val stats = userManager.getUser(player).getStats();

        return (long) ((bee.getProductionAmount()) *
                stats.get(Stats.CONVERT_RATE) *
                stats.get(Stats.HONEY_PER_POLLEN));
    }

//    public void createToken() {
//        val abilities = type.getAbilities();
//        if ((abilities == null) || !user.isOnPollen()) return;
//
//        val current = System.currentTimeMillis();
//
//        val rate = user.getStats().get(Stats.BEE_ABILITY_RATE);
//        //val random = 30 + new Random().nextInt(10); todo: remove
//        val random = 5;
//        val cooldown = random * 1_000 - 30 * 1_000 * rate;
//
//        if (lastToken < current - cooldown) {
//            lastToken = current;
//
//            val ability = Arrays.stream(abilities)
//                    .filter(a -> a.getType().equals(Ability.AbilityType.POLLEN))
//                    .findFirst()
//                    .orElse(null);
//
//            new ModTransfer()
//                    .writeUUID(uuid)
//                    .writeString(ability.getTexture())
//                    .send("beeswarm:create_t");
//        }
//    }
//
//    public void collectToken(User user, ModTransfer data) {
//        val name = data.readString();
//        val ability = Arrays.stream(type.getAbilities())
//                .filter(a -> a.getTexture().equals(name))
//                .findFirst()
//                .orElse(null);
//
//        val loc = new Location(
//                user.getPlayer().getWorld(),
//                data.readDouble(),
//                data.readDouble(),
//                data.readDouble()
//        );
//
//        ability.activate(user, this, loc);
//    }
//
//    @PlayerConsumer
//    public static final Consumer<Player> playerConsumer = player -> {
//        val type = player.getLocation().subtract(0, 1, 0).getBlock().getType();
//        val user = User.getUser(player);
//
//        user.setOnPollen((type == Material.GRASS) || (type == Material.WOOL));
//    };
//
//    public static void collectToken(Player player, ModTransfer data) {
//        val user = User.getUser(player);
//
//        val bee = Bee.getBee(user, data.readUUID());
//        bee.collectToken(user, data);
//    }
//
//
//    public static void gather(Player player, ModTransfer data) {
//        val user = User.getUser(player);
//        val bee = Bee.getBee(user, data.readUUID());
//
//        val bLoc = new Location(
//                player.getWorld(),
//                data.readDouble(),
//                data.readDouble(),
//                data.readDouble()
//        );
//
//        val fb = Field.getBlock(bLoc.getBlock());
//
//        bee.gather(fb);
//    }
//
//    @RepeatingTask(period = 20)
//    public class Token extends BukkitRunnable {
//        @Override
//        public void run() {
//            userManager.get.values().forEach(u -> u.getBees().forEach(Bee::createToken));
//        }
//    }
}
