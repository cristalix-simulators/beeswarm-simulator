package org.matswuuu.hive.bee;

import lombok.Getter;
import lombok.Setter;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Thread;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Getter
@Setter
public class Bee {
    private static final TreeMap<Long, Integer> LEVEL_BOND = new TreeMap<Long, Integer>() {{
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

    private final UUID uuid;
    private final User user;
    private BeeType type;
    private int damage;
    private int level = 1;
    private Long bond = 0L;
    private boolean gifted = false;
    private int gatherAmount;
    private int productionAmount;

    private long lastToken = 0;

    public Bee(UUID uuid, User user, BeeType type) {
        this.uuid = uuid;
        this.user = user;
        this.type = type;
        this.damage = type.getDamage();
        this.gatherAmount = type.getGatherAmount();
        this.productionAmount = type.getProductionAmount();

        user.getBees().add(this);

        createEntity();
    }

    public static Bee getBee(User user, UUID uuid) {
        return user.getBees().stream()
                .filter(b -> b.getUuid().equals(uuid))
                .findFirst()
                .orElse(null);
    }

    private void createEntity() {
        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", type.name().toLowerCase());
        val texture = ItemModifier
                .modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .get();

        val data = new ModTransfer()
                .writeUUID(uuid)
                .writeItem(texture);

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
        levelUp();
    }

    private void levelUp() {
        val key = LEVEL_BOND.floorEntry(bond).getKey();
        if (key <= bond) {
            gatherAmount += (int) (gatherAmount * 0.1);
            productionAmount += (int) (productionAmount * 0.1);
            level++;
        }
    }

    public void gather(FlowerBlock fb) {
        user.addPollen(fb, gatherAmount * user.getStats().get(Stats.BEE_POLLEN));
    }

    public long produce() {
        val stats = user.getStats();

        return (long) ((productionAmount) *
                stats.get(Stats.CONVERT_RATE) *
                stats.get(Stats.HONEY_PER_POLLEN));
    }

    public void createToken() {
        val abilities = type.getAbilities();
        if ((abilities == null) || !user.isOnPollen()) return;

        val current = System.currentTimeMillis();

        val rate = user.getStats().get(Stats.BEE_ABILITY_RATE);
        //val random = 30 + new Random().nextInt(10); todo: remove
        val random = 5;
        val cooldown = random * 1_000 - 30 * 1_000 * rate;

        if (lastToken < current - cooldown) {
            lastToken = current;

            val ability = Arrays.stream(abilities)
                    .filter(a -> a.getType().equals(Ability.AbilityType.POLLEN))
                    .findFirst()
                    .orElse(null);

            new ModTransfer()
                    .writeUUID(uuid)
                    .writeString(ability.getTexture())
                    .send("beeswarm:create_t");
        }
    }

    public void collectToken(User user, ModTransfer data) {
        val name = data.readString();
        val ability = Arrays.stream(type.getAbilities())
                .filter(a -> a.getTexture().equals(name))
                .findFirst()
                .orElse(null);

        val loc = new Location(
                user.getPlayer().getWorld(),
                data.readDouble(),
                data.readDouble(),
                data.readDouble()
        );

        ability.activate(user, this, loc);
    }

    @Thread(period = 20)
    public static class Token extends BukkitRunnable {
        @Override
        public void run() {
            User.getUsers().values().forEach(u -> u.getBees().forEach(Bee::createToken));
        }
    }
}
