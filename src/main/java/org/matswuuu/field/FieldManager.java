package org.matswuuu.field;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import lombok.val;
import net.minecraft.server.v1_12_R1.BlockPosition;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Manager;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.mob.Mob;
import org.matswuuu.structures.Worlds;
import org.matswuuu.utils.Utils;

import java.io.File;
import java.util.*;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Getter
@Manager
@Singleton
public final class FieldManager {
    private final Map<String, Field> fields = new HashMap<>();

    @Inject
    public FieldManager() {
        val file = new File(CONFIG_PATH, "fields.yml");
        val config = YamlConfiguration.loadConfiguration(file);

        for (val path : config.getKeys(false)) {
            val configSection = config.getConfigurationSection(path);
            val name = configSection.getString("name");
            val fieldColor = Field.FieldColor.valueOf(configSection.getString("color"));
            val worlds = Worlds.valueOf(configSection.getString("world"));
            val pos1 = configSection.getIntegerList("pos1");
            val pos2 = configSection.getIntegerList("pos2");
            val value = configSection.getInt("value");

            val colorsSection = config.getConfigurationSection(path + ".colors");
            val ymlCost = colorsSection.getValues(true);
            val colors = new TreeMap<Integer, Field.FlowerColor>();
            ymlCost.forEach((k, v) -> colors.put((Integer) v, Field.FlowerColor.valueOf(k)));

            val mobs = new LinkedList<Mob>();
//            if (configSection.contains("mobs")) {
//                configSection.getStringList("mobs")
//                        .forEach(n -> mobs.add(n));
//            }

            val field = new Field(name, fieldColor, worlds, pos1, pos2, value, colors, mobs);

            val world = worlds.getWorld();
            val loc1 = new Location(world, pos1.get(0), pos1.get(1), pos1.get(2));
            val loc2 = new Location(world, pos2.get(0), pos2.get(1), pos2.get(2));

            val random = new Random();

            val area = new HashSet<FlowerBlock>();
            val blocks = Utils.getVolume(loc1, loc2);
            blocks.forEach(l -> {
                val entry = colors.floorEntry(random.nextInt(100));
                val color = entry.getValue();

                area.add(new FlowerBlock(world, l.getBlockX(), l.getBlockY(), l.getBlockZ(), color, value, field));

                val nmsWorld = ((CraftWorld) world).getHandle();
                val bp = new BlockPosition(l.getBlockX(), l.getBlockY(), l.getBlockZ());
                val ibd = net.minecraft.server.v1_12_R1.Block.getByCombinedId(35 + (color.getIds()[value] << 12));

                nmsWorld.setTypeAndData(bp, ibd, 2);
            });

            field.setArea(area);
            fields.put(path, field);
        }
    }

    public FlowerBlock getBlock(Block block) {
        for (val f : fields.values()) {
            for (val fb : f.getArea()) {
                if (fb.getBlock().equals(block)) return fb;
            }
        }
        return null;
    }

    public Field getField(Block block) {
        for (val f : fields.values()) {
            for (val fb : f.getArea()) {
                if (fb.getBlock().equals(block)) return f;
            }
        }
        return null;
    }

    public Location getMid(Block block) {
        val field = getField(block);
        if (field == null) return null;

        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        val x = (pos1.get(0) + pos2.get(0)) / 2;
        val z = (pos1.get(2) + pos2.get(2)) / 2;

        return new Location(field.getWorlds().getWorld(), x, pos1.get(1), z);
    }

    public Location getMid(Location loc) {
        return getMid(loc.getBlock());
    }

    @RepeatingTask(period = 20 * 3)
    public class BlockUpdater extends BukkitRunnable {
        @Override
        public void run() {
            for (val field : fields.values()) {
                field.getArea().forEach(FlowerBlock::increase);
            }
        }
    }

    @RepeatingTask(period = 20)
    public class GooRemover extends BukkitRunnable {
        @Override
        public void run() {
            for (val field : fields.values()) {
                field.getArea().forEach(FlowerBlock::removeGoo);
            }
        }
    }
}
