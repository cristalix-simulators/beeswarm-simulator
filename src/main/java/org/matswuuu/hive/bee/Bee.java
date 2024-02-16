package org.matswuuu.hive.bee;

import lombok.Getter;
import lombok.Setter;
import lombok.val;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Thread;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.ItemBuilder;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Getter
@Setter
public class Bee {
    private static final TreeMap<Integer, Long> LEVEL_BOND = new TreeMap<Integer, Long>() {{
        put(2, 10L);
        put(3, 50L);
        put(4, 250L);
        put(5, 1_000L);
        put(6, 5_000L);
        put(7, 20_000L);
        put(8, 80_000L);
        put(9, 350_000L);
        put(10, 800_000L);
    }};

    private final UUID uuid;
    private final User user;
    private BeeType type;
    private int damage;
    private int level = 1;
    private Long bond = 0L;
    private boolean gifted = false;
    private int gatherAmount = 0;
    private int productionAmount = 0;

    private long lastToken = System.currentTimeMillis();
    private boolean onPollen = false;

    public Bee(UUID uuid, User user, BeeType type) {
        this.uuid = uuid;
        this.user = user;
        this.type = type;
        this.damage = type.getDamage();

        user.getBees().add(this);

        createEntity();
    }

    private void createEntity() {
        HashMap<String, String> tags = new HashMap<String, String>(){{
            put("beeswarm", type.name().toLowerCase());
        }};
        ItemStack texture = ItemBuilder.builder()
                .material(Material.STONE)
                .stringTags(tags)
                .build()
                .toItemStack();

        ModTransfer data = new ModTransfer()
                .writeUUID(uuid)
                .writeItem(texture);

        for (Treat value : Treat.values()) {
            data.writeString(value.name());
            data.writeInt(1);
        }

        data.send("beeswarm:create_bee", user.getPlayer());
    }

    public void update(BeeType type) {
        this.type = type;
    }

    public void feed(Treat item, int amount) {
        long b;
        if (type.getColor().getFavoriteTreats().contains(item)) b = 50;
        else b = item.getBond();

        bond += b * amount;
    }

    public void gather() {

    }

    public long produce() {
        val stats = user.getStats();

        return (long) ((type.getProductionAmount() + productionAmount) *
                stats.get(Stats.CONVERT_RATE) * stats.get(Stats.HONEY_PER_POLLEN));
    }

    public void createToken() {
        long current = System.currentTimeMillis();
        if (lastToken < current - 30 * 1_000) {
            lastToken = current;

            val abilities = type.getAbilities();
            val ability = abilities[new Random().nextInt(abilities.length)];

            new ModTransfer()
                    .writeUUID(uuid)
                    .writeString(ability.getName())
                    .send("beeswarm:create_t");
        }
    }

    public void collectToken() {

    }

    @Thread(period = 1)
    private static class Token extends BukkitRunnable {

        @Override
        public void run() {
            User.getUsers().values().forEach(u -> u.getBees().forEach(Bee::createToken));
        }
    }
}
