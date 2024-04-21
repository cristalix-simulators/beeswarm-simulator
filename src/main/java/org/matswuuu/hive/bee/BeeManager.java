package org.matswuuu.hive.bee;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.*;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.events.player.PlayerStatsChangeEvent;
import org.matswuuu.hive.bee.abilities.AbstractAbility;
import org.matswuuu.token.TokenManager;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.hive.bee.abilities.AbilityManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Objects;
import java.util.Random;
import java.util.UUID;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BeeManager implements Listener {

    UserManager userManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    AbilityManager abilityManager;

    @Inject
    public BeeManager(UserManager userManager, ItemManager itemManager,
                      FieldManager fieldManager, AbilityManager abilityManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.abilityManager = abilityManager;

        ModTransfer.registerChannel("bss:gather", this::gather);
    }

    @EventHandler
    public void onPlayerStatsChange(PlayerStatsChangeEvent event) {
        if (event.getStats() != Stats.BEE_ATTACK) return;

        val value = event.getValue();
        val player = event.getPlayer();

        new ModTransfer()
                .writeDouble(value)
                .send("bss:dmg_multiplier", player);
    }

    public Bee createBee(User user, int index, JsonElement json) {
        val bee = GsonUtility.getGson(json, Bee.class);

        val stats = user.getStats();
        val additionalDamage = switch (bee.getColor()) {
            case COLORLESS -> Stats.BEE_COLORLESS_ATTACK;
            case BLUE -> Stats.BEE_BLUE_ATTACK;
            case RED -> Stats.BEE_RED_ATTACK;
        };
        bee.setDamage((int) (bee.getDamage() + stats.get(additionalDamage)));

        user.getBees().put(index, bee);
        createEntity(index, bee, user.getPlayer());

        return bee;
    }

    private void createEntity(int index, Bee bee, Player player) {
        val texture = Utils.getTexturedItemStack(bee.getName());

        new ModTransfer()
                .writeUUID(bee.getUuid())
                .writeInt(index)
                .writeInt(bee.getDamage())
                .writeItem(texture)
                .send("bss:create_bee", player);
    }

    public Bee getBee(Player player, int index) {
        User user = player.getBungeePlayer();
        return user.getBees().get(index);
    }

    public long getAverage(Player player) {
        User user = player.getBungeePlayer();
        val bees = user.getBees();

        val beesAmount = bees.values().stream()
                .filter(Objects::nonNull)
                .count();

        var total = 0;
        for (val b : bees.values()) {
            if (b != null) total += b.getLevel();
        }

        return total / beesAmount;
    }

    private void gather(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        val bee = getBee(player, data.readInt());
        val worldName = data.readString();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        val fb = fieldManager.getFlowerBlock(worldName, x, y, z);

        val pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN);
        fieldManager.addPollen(player, fb, pollen);
    }

}
