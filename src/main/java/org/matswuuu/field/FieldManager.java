package org.matswuuu.field;

import com.google.common.collect.ImmutableSortedMap;
import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import kotlin.text.Charsets;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.val;
import net.minecraft.server.v1_12_R1.BlockPosition;
import org.apache.commons.io.IOUtils;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.GsonManager;
import org.matswuuu.annotations.ConfigDeserializer;
import org.matswuuu.annotations.Manager;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.mob.Mob;
import org.matswuuu.structures.LocationWorld;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.utils.Utils;

import javax.xml.stream.events.Characters;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Getter
@Manager
@Singleton
public final class FieldManager {
    private final WorldsManager worldsManager;
    private final GsonManager gsonManager;
    private final Map<String, Field> fields = new HashMap<>();

    @Inject
    public FieldManager(WorldsManager worldsManager, GsonManager gsonManager) {
        this.worldsManager = worldsManager;
        this.gsonManager = gsonManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"fields.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new Gson();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val field = gson.fromJson(l, Field.class);

                val value = field.getValue();

                val pos1 = field.getPos1();
                val pos2 = field.getPos2();
                val world = field.getWorlds().getWorld();
                System.out.println(world);
                val loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
                val loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);

                val random = new Random();
                val area = new HashSet<FlowerBlock>();
                val blocks = Utils.getVolume(loc1, loc2);
//
//                blocks.forEach(b -> {
//                    val colors = field.getColors().entrySet().stream().collect(
//                            Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
//                    val color = new TreeMap<Integer, Field.FlowerColor>() {{
//                        putAll(colors);
//                    }}.floorEntry(random.nextInt(100)).getValue();
//
//                    val x = b.getBlockX();
//                    val y = b.getBlockY();
//                    val z = b.getBlockZ();
//
//                    area.add(new FlowerBlock(world, x, y, z, color, value));
//
//                    val nmsWorld = ((CraftWorld) world).getHandle();
//                    val bp = new BlockPosition(x, y, z);
//                    val ibd = net.minecraft.server.v1_12_R1.Block.getByCombinedId(35 + (color.getIds()[value] << 12));
//
//                    nmsWorld.setTypeAndData(bp, ibd, 2);
//                });

//                field.setArea(area);
                fields.put(field.getName(), field);
            }
        } catch (IOException ignore) {}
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

        val x = (pos1[0] + pos2[0]) / 2;
        val z = (pos1[2] + pos2[2]) / 2;

        return new Location(field.getWorlds().getWorld(), x, pos1[1], z);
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
