package org.matswuuu.hive.bee;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.*;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.bee.abilities.TokenManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BeeManager {
    private static final TreeMap<Long, Integer> LEVEL_BOND = new TreeMap<>() {{
        put(0L, 1);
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
    TokenManager tokenManager;

    @Inject
    public BeeManager(UserManager userManager, ItemManager itemManager,
                      FieldManager fieldManager, TokenManager tokenManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.tokenManager = tokenManager;

        ModTransfer.registerChannel("bss:gather", (p, data) -> {
            val bee = getBee(p, data.readUUID());
            val worldName = data.readString();
            val x = data.readDouble();
            val y = data.readDouble();
            val z = data.readDouble();

            val fb = fieldManager.getFlowerBlock(worldName, x, y, z);

            gather(bee, fb, p);
        });
        ModTransfer.registerChannel("bss:collect_token", this::collectToken);
    }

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

    private void gather(Bee bee, FlowerBlock fb, Player player) {
        User user = player.getBungeePlayer();
        val pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN);
        fieldManager.addPollen(player, fb, pollen);
    }

    public long produce(Player player, Bee bee) {
        User user = player.getBungeePlayer();
        val stats = user.getStats();

        return (long) ((bee.getProductionAmount()) *
                stats.get(Stats.CONVERT_RATE) *
                stats.get(Stats.HONEY_PER_POLLEN));
    }

    private void collectToken(Player player, ModTransfer data) {
        val tokenUuid = data.readUUID();
        val beeUuid = data.readUUID();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        val bee = getBee(player, beeUuid);
        val block = new Location(player.getWorld(), x, y, z).getBlock();
        val fb = fieldManager.getFlowerBlock(block);
        if (fb == null) return;

        tokenManager.collectToken(player, tokenUuid, bee, fb);
    }
}
