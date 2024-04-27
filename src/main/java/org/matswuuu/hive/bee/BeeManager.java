package org.matswuuu.hive.bee;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.player.UserStatsChangeEvent;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.hive.bee.abilities.AbilityManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;

import java.util.Objects;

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

        UserModTransfer.registerUserChannel("bss:gather", this::gather);
    }

    @EventHandler
    public void onPlayerStatsChange(UserStatsChangeEvent event) {
//        if (event.getStats() == Stats.BEE_ATTACK) {
//            val player = event.getPlayer();
////            val additionalDamage = switch (bee.getColor()) {
////                case COLORLESS -> Stats.BEE_COLORLESS_ATTACK;
////                case BLUE -> Stats.BEE_BLUE_ATTACK;
////                case RED -> Stats.BEE_RED_ATTACK;
//            new ModTransfer()
//                    .writeDouble(event.getValue())
//                    .send("bss:dmg_multiplier", player);
//        }
    }

    public Bee createBee(User user, int index, JsonElement json) {
        if (index >= 50) throw new IllegalArgumentException("Bee index is out of range");
        val bee = GsonUtility.getGson(json, Bee.class);

        val stats = user.getStats();
        val additionalDamage = switch (bee.getColor()) {
            case COLORLESS -> Stats.BEE_COLORLESS_ATTACK;
            case BLUE -> Stats.BEE_BLUE_ATTACK;
            case RED -> Stats.BEE_RED_ATTACK;
        };
        bee.setDamage((int) (bee.getDamage() + stats.get(additionalDamage)));

        val bees = user.getBees();
        val previousBee = bees.get(index);
        if (previousBee != null)
            new UserModTransfer()
                    .writeUUID(previousBee.getUuid())
                    .send("bss:remove_bee", user);

        bees.put(index, bee);
        createEntity(user, index, bee);

        return bee;
    }

    private void createEntity(User user, int index, Bee bee) {
        val texture = Utils.getTexturedItemStack(bee.getName());

        new UserModTransfer()
                .writeUUID(bee.getUuid())
                .writeInt(index)
                .writeInt(bee.getDamage())
                .writeItem(texture)
                .send("bss:create_bee", user);
    }

    public Bee getBee(User user, int index) {
        return user.getBees().get(index);
    }

    public Bee getBee(User user, String name) {
        return user.getBees().values().stream()
                .filter(b -> b.getName().equals(name))
                .findAny()
                .orElse(null);
    }

    public long getAverage(User user) {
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

    private void gather(User user, UserModTransfer data) {
        val bee = getBee(user, data.readInt());
        val worldName = data.readString();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        val fb = fieldManager.getFlowerBlock(worldName, x, y, z);

        val pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN);
        fieldManager.addPollen(user, fb, pollen);
    }

}
