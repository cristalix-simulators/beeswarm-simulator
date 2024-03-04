package org.matswuuu.field;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.val;
import net.minecraft.server.v1_12_R1.BlockPosition;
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

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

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

        try (val reader = Files.newBufferedReader(Paths.get("fields.json"),
                StandardCharsets.UTF_8)) {

            val parser = new JsonParser();
            val array = parser.parse(reader).getAsJsonArray();

            for (val l : array) {
                val field = gsonManager.fromJson(l.getAsJsonObject(), Field.class);

                val pos1 = field.getPos1();
                val pos2 = field.getPos2();

                val world = field.getWorlds().getWorld();
                val loc1 = new Location(world, pos1.get(0).getAsInt(), pos1.get(1).getAsInt(), pos1.get(2).getAsInt());
                val loc2 = new Location(world, pos2.get(0).getAsInt(), pos2.get(1).getAsInt(), pos2.get(2).getAsInt());

                val random = new Random();

                val area = new HashSet<FlowerBlock>();
                val blocks = Utils.getVolume(loc1, loc2);
                blocks.forEach(b -> {
                    val entry = field.getColors().floorEntry(random.nextInt(100));
                    val color = entry.getValue();

                    area.add(new FlowerBlock(world, b.getBlockX(), b.getBlockY(), b.getBlockZ(), color, field.getValue(), field));

                    val nmsWorld = ((CraftWorld) world).getHandle();
                    val bp = new BlockPosition(b.getBlockX(), b.getBlockY(), b.getBlockZ());
                    val ibd = net.minecraft.server.v1_12_R1.Block.getByCombinedId(35 + (color.getIds()[field.getValue()] << 12));

                    nmsWorld.setTypeAndData(bp, ibd, 2);
                });

                field.setArea(area);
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

        val x = (pos1.get(0).getAsInt() + pos2.get(0).getAsInt()) / 2;
        val z = (pos1.get(2).getAsInt() + pos2.get(2).getAsInt()) / 2;

        return new Location(field.getWorlds().getWorld(), x, pos1.get(1).getAsInt(), z);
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

    @ConfigDeserializer
    public class Deserializer implements JsonDeserializer<Field> {
        @Override
        public Field deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val fieldColor = Field.FieldColor.valueOf(
                    jsonObject.get("fieldColor").getAsString());
            val world = worldsManager.getLocationWorld(
                    jsonObject.get("world").getAsString());
            val pos1 = jsonObject.get("pos1").getAsJsonArray();
            val pos2 = jsonObject.get("pos2").getAsJsonArray();
            val value = jsonObject.get("value").getAsInt();
            val gson = new Gson();
            val colors = gson.fromJson(
                    jsonObject.get("value").getAsJsonObject(), TreeMap.class);

            return new Field(name, localizedName, fieldColor, world, pos1, pos2, value, colors, new ArrayList<>());
        }
    }
}
