package org.matswuuu.field;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import net.minecraft.server.v1_12_R1.BlockPosition;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Manager;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;

import java.util.*;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class FieldManager {
    UserManager userManager;
    WorldsManager worldsManager;
    Map<String, Field> fields = new HashMap<>();

    @Inject
    public FieldManager(UserManager userManager, WorldsManager worldsManager) {
        this.userManager = userManager;
        this.worldsManager = worldsManager;

        List<Field> fieldsList = GsonUtility.getGsonList("fields.json");
        for (val field : fieldsList) {
            field.setArea(createArea(field));
            fields.put(field.getName(), field);
        }
    }

    private Set<FlowerBlock> createArea(Field field) {
        val value = field.getValue();

        val pos1 = field.getPos1();
        val pos2 = field.getPos2();
        val world = worldsManager.getWorld(
                field.getWorld()).getWorld();

        val loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
        val loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);

        val random = new Random();
        val area = new HashSet<FlowerBlock>();
        val blocks = Utils.getVolume(loc1, loc2);

        for (val b : blocks) {
            val colors = field.getColors();
            val entry = colors.higherEntry(
                    random.nextDouble(colors.floorKey(1.0)));

            val color = entry.getValue();
            val x = b.getBlockX();
            val y = b.getBlockY();
            val z = b.getBlockZ();

            area.add(new FlowerBlock(world, x, y, z, color, value));

            val nmsWorld = ((CraftWorld) world).getHandle();
            val bp = new BlockPosition(x, y, z);
            val ibd = net.minecraft.server.v1_12_R1.Block.getByCombinedId(35 + (color.getIds()[value] << 12));

            nmsWorld.setTypeAndData(bp, ibd, 2);
        }

        return area;
    }

    public FlowerBlock getFlowerBlock(Block block) {
        for (val f : fields.values()) {
            for (val fb : f.getArea()) {
                if (fb.getBlock().equals(block)) return fb;
            }
        }
        return null;
    }

    public FlowerBlock getFlowerBlock(String worldName, double x, double y, double z) {
        val world = worldsManager.getWorld(worldName);
        val block = new Location(world.getWorld(), x, y, z).getBlock();
        return getFlowerBlock(block);
    }

    public Field getField(Block block) {
        for (val f : fields.values()) {
            for (val fb : f.getArea()) {
                if (fb.getBlock().equals(block)) return f;
            }
        }
        return null;
    }

    public Field getField(FlowerBlock fb) {
        for (val f : fields.values()) {
            if (f.getArea().contains(fb)) return f;
        }
        return null;
    }


    public Location getMid(Block block) {
        val field = getField(block);
        if (field == null) return null;

        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        val x = (pos1[0] + pos2[0]) / 2;
        val z = (pos1[2] + pos2[2]) / 2;

        val world = worldsManager.getWorld(
                field.getWorld()).getWorld();

        return new Location(world, x, pos1[1], z);
    }

    public Location getMid(Location loc) {
        return getMid(loc.getBlock());
    }

    public void addPollen(Player player, FlowerBlock fb, double collected) {
        Stats pMultiplier;
        Stats pInstant = switch (fb.getColor()) {
            case RED -> {
                pMultiplier = Stats.RED_POLLEN;
                yield Stats.INSTANT_RED_CONVERSION;
            }
            case BLUE -> {
                pMultiplier = Stats.BLUE_POLLEN;
                yield Stats.INSTANT_BLUE_CONVERSION;
            }
            case WHITE -> {
                pMultiplier = Stats.WHITE_POLLEN;
                yield Stats.INSTANT_WHITE_CONVERSION;
            }
        };

        User user = player.getBungeePlayer();
        val pollen = user.getPollen();
        var honey = user.getHoney();
        val capacity = user.getCapacity();
        val stats = user.getStats();

        var all = (collected + fb.getValue() * stats.get(pMultiplier)) * stats.get(Stats.POLLEN);

        val percent = getField(fb).getBoostPercent().get(player.getUniqueId());
        all += all * (percent == null ? 1 : percent);
        if (fb.getGoo() != 0) honey += all * 0.4;

        if (pollen + all > capacity) {
            user.setCapacity(pollen);
            Anime.killboardMessage(user.getPlayer(), "§cРюкзак полный!");
            return;
        }

        var h = all * stats.get(pInstant);
        honey += h;

        all -= h;
        h = all * stats.get(Stats.INSTANT_CONVERSION);

        user.setHoney(honey + h);
        user.setPollen(pollen + all - h);
    }

    @RepeatingTask(period = 20 * 3)
    public class BlockUpdater extends BukkitRunnable {
        @Override
        public void run() {
            for (val field : fields.values()) {
                val area = field.getArea();
                for (val fb : area)
                    fb.increase();
            }
        }
    }

    @RepeatingTask(period = 20)
    public class GooRemover extends BukkitRunnable {
        @Override
        public void run() {
            for (val field : fields.values()) {
                val area = field.getArea();
                for (val fb : area)
                    fb.removeGoo();
            }
        }
    }
}
