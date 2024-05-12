package org.matswuuu.field;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.structures.WorldData;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.ProbabilityMap;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.user.User;
import ru.cristalix.core.build.models.Box;

import java.lang.reflect.Type;
import java.util.*;

@GsonDeserializer(clazz = Field.class, files = {"fields"})
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class FieldManager implements InitializableManager, JsonDeserializer<Field> {

    Map<String, Field> fields = new HashMap<>();
    GsonManager gsonManager;
    WorldManager worldManager;

    @Override
    public void initialize() {
        List<Field> gsonList = gsonManager.getGsonList("fields.json");
        for (val field : gsonList)
            fields.put(field.getName(), field);
    }

    public Field getField(String fieldName) {
        return fields.get(fieldName);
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
        val world = worldManager.getWorldData(worldName);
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

    public Field getField(User user) {
        val player = user.getPlayer();
        val loc = player.getLocation().clone().subtract(0, 1, 0);

        return getField(loc.getBlock());
    }

    public Location getMid(Field field) {
        val pos1 = field.getPos1();
        val pos2 = field.getPos2();
        val x = (pos1.getX() + pos2.getX()) / 2;
        val z = (pos1.getZ() + pos2.getZ()) / 2;

        val world = worldManager.getWorldData(field.getWorld()).getWorld();
        return new Location(world, x, pos1.getY() , z);
    }

    public Field getRandomField(long beesRequired) {
        val fieldList = fields.values().stream()
                .filter(f -> f.getBeesRequired() <= beesRequired)
                .toList();
        val random = new Random();

        return fieldList.get(random.nextInt(fieldList.size()));
    }

    public boolean isUserOnField(User user) {
        val field = getField(user);
        if (field == null) {
            Utils.sendMessage(user, "beeswarm.field.notification");
            return true;
        }

        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public Field deserialize(JsonElement json, Type type,
                             JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val fieldColor = Field.FieldColor.valueOf(
                jsonObject.get("fieldColor").getAsString());
        val beesRequired = jsonObject.get("beesRequired").getAsInt();
        val value = jsonObject.get("value").getAsInt();

        val colorsBuilder = new ProbabilityMap.Builder<Field.FlowerColor>();
        for (val e : jsonObject.get("colors").getAsJsonObject().entrySet())
            colorsBuilder.put(e.getValue().getAsInt(), Field.FlowerColor.valueOf(e.getKey()));
        val colors = colorsBuilder.build();

        Pair<WorldData, Box> pair = worldManager.getZoneAndWorld(name);
        val world = pair.getFirst().getWorld();
        val box = pair.getSecond();
        val area = new ArrayList<FlowerBlock>();

        for (val l : worldManager.getVolume(world, box)) {
            val color = colors.get();
            val x = l.getBlockX();
            val y = l.getBlockY();
            val z = l.getBlockZ();

            area.add(new FlowerBlock(world, x, y, z, color, value,
                    fieldColor == Field.FieldColor.INFINITY));

            val block = l.getBlock();
            block.setType(Material.WOOL);
            block.setData((byte) color.getIds()[value]);
        }

        List<String> mobs = jsonObject.has("mobs") ?
                GsonUtility.getGsonList(jsonObject.get("mobs"), List.class) :
                new ArrayList<>();

        val worldName = worldManager.getWorld(name).worldName();

        return new Field(name, localizedName, fieldColor, worldName, box.getA(), box.getB(), beesRequired,
                value, mobs, area);
    }

    @RepeatingTask(period = 20 * 3)
    public class BlockUpdater extends BukkitRunnable {

        @Override
        public void run() {
            for (val field : fields.values())
                for (val fb : field.getArea())
                    fb.increase();
        }

    }

    @RepeatingTask(period = 20)
    public class GooRemover extends BukkitRunnable {

        @Override
        public void run() {
            for (val field : fields.values())
                for (val fb : field.getArea())
                    fb.removeGoo();
        }

    }
}
