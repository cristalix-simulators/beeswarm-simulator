package org.matswuuu.hive.bee;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.player.UserStatsChangeEvent;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.structures.WorldsManager;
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
import java.util.TreeMap;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BeeManager implements Listener {

    @Getter
    TreeMap<Long, Integer> LEVEL_BOND = new TreeMap<>() {{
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
    WorldsManager worldsManager;
    FieldManager fieldManager;

    @Inject
    public BeeManager(WorldsManager worldsManager, FieldManager fieldManager) {
        this.worldsManager = worldsManager;
        this.fieldManager = fieldManager;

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
        if (index >= 50)
            throw new IllegalArgumentException("Bee index is out of range");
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

        worldsManager.unlockWorldsGui(user);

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
                .filter(b -> (b != null) && b.getName().equals(name))
                .findAny()
                .orElse(null);
    }

    public void feed(Bee bee, Treat treat, int amount) {
        val favoriteTreats = bee.getColor().getFavoriteTreats();

        if (treat.getName().equals("star_treat"))
            bee.setGifted(true);

        long bond = favoriteTreats.contains(treat.getName()) ? 50 : treat.getBond();
        increaseBond(bee, bond * amount);
    }

    public void increaseBond(Bee bee, long b) {
        bee.setBond(bee.getBond() + b);
        val bond = bee.getBond();

        val floorEntry = LEVEL_BOND.floorEntry(bond);
        bee.setLevel(floorEntry.getValue());

        val higherEntry = LEVEL_BOND.higherEntry(bond);
        if ((higherEntry != null) && (higherEntry.getKey() <= bond))
            bee.setLevel(higherEntry.getValue());

        bee.update();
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
