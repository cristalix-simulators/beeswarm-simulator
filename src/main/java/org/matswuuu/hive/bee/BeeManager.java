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
        ModTransfer.registerChannel("bss:bee_attack_mob", this::attackMob);
    }

    public Bee createBee(UUID uuid, JsonElement json, User user) {
        val bee = GsonUtility.getGson(json, Bee.class);
        bee.setUuid(uuid);

        bee.getAbilities().add("pollenMark");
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

    private void gather(Bee bee, FlowerBlock fb, Player player) {
        User user = player.getBungeePlayer();
        val pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN);
        fieldManager.addPollen(player, fb, pollen);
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

    private void attackMob(Player player, ModTransfer data) {
        val beeUuid = data.readUUID();
        val mobUuid = data.readUUID();
        val bee = getBee(player, beeUuid);

        val damage = bee.getDamage(); // todo: count damage

        new ModTransfer()
                .writeUUID(mobUuid)
                .writeInt(damage)
                .send("bss:bee_deal_damage", player);

    }
}
