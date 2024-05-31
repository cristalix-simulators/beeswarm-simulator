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
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.field.UserIntersectFieldEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.UserManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.*;
import org.matswuuu.world.WorldData;
import org.matswuuu.utils.annotations.GsonSerializer;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.User;
import ru.cristalix.core.build.models.Box;

import java.lang.reflect.Type;
import java.util.*;

@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class FieldManager implements InitializableManager, JsonDeserializer<Field> {

    Map<String, Field> fields = new HashMap<>();
    GsonManager gsonManager;
    WorldManager worldManager;
    UserRepository userRepository;

    @Override
    public void initialize() {
        List<Field> gsonList = gsonManager.getGsonList("fields.json", Field.class);
        for (val field : gsonList)
            fields.put(field.getName(), field);
    }

    public Field getField(String fieldName) {
        return fields.get(fieldName);
    }

    public FlowerBlock getFlowerBlock(Block block) {
        for (val f : fields.values())
            for (val fb : f.getArea())
                if (fb.getBlock().equals(block)) return fb;

        return null;
    }

    public Field getField(Block block) {
        for (val f : fields.values())
            if (f.getAabb().contains(block)) return f;

        return null;
    }

    public Field getField(FlowerBlock fb) {
        for (val f : fields.values())
            if (f.getArea().contains(fb)) return f;

        return null;
    }

    public Field getField(Player player) {
        val loc = player.getLocation();
        return getField(loc.getBlock());
    }

    public Field getField(User user) {
        return getField(user.getPlayer());
    }

    public Location getMid(Field field) {
        val aabb = field.getAabb();
        val pos1 = aabb.getMin();
        val pos2 = aabb.getMax();
        val x = (pos1.getX() + pos2.getX()) / 2;
        val z = (pos1.getZ() + pos2.getZ()) / 2;

        val world = worldManager.getWorldData(field.getWorld()).getWorld();
        return new Location(world, x, pos1.getY() , z);
    }

    public Field getRandomField(long beesRequired, Field... except) {
        val exceptList = List.of(except);
        val fieldList = fields.values().stream()
                .filter(f -> (f.getBeesRequired() <= beesRequired) &&
                        (f.getFieldColor() != Field.FieldColor.INFINITY) &&
                        !exceptList.contains(f))
                .toList();
        val random = new Random();

        return fieldList.get(random.nextInt(fieldList.size()));
    }

    public boolean isOnField(User user) {
        val field = getField(user);
        if (field == null) {
            MessageUtil.sendMessage(user, "beeswarm.field.notification");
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
        val worldData = pair.getFirst();
        val world = worldData.getWorld();
        val worldName = worldData.worldName();
        val box = pair.getSecond();
        val aabb = new AxisAlignedBB(world, box).addMaxY(5);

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

        return new Field(name, localizedName, fieldColor, worldName, aabb, beesRequired, value, area);
    }

    @RepeatingTask(period = 20 * 3)
    public final class BlockUpdater extends BukkitRunnable {

        @Override
        public void run() {
            for (val field : fields.values())
                for (val fb : field.getArea())
                    fb.increase();
        }

    }

    @RepeatingTask(period = 20)
    public final class GooRemover extends BukkitRunnable {

        @Override
        public void run() {
            for (val field : fields.values())
                for (val fb : field.getArea())
                    fb.removeGoo();
        }

    }

    @RepeatingTask(period = 1)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public final class FieldIntersection extends BukkitRunnable {

        Map<UUID, Field> intersected = new HashMap<>();

        @Override
        public void run() {
            for (val user : userRepository.getOnlineUsers()) {
                val uuid = user.getUuid();
                val player = user.getPlayer();
                val playerLocation = player.getLocation();

                for (val field : fields.values()) {
                    val isOnArea = field.getAabb().contains(playerLocation);
                    val intersects = intersected.get(uuid) != null;

                    if (isOnArea && intersects) {
                        new UserIntersectFieldEvent(user, field, true).callEvent();
                        intersected.remove(uuid);
                    } else if (!isOnArea && intersects) {
                        new UserIntersectFieldEvent(user, field, false).callEvent();
                        intersected.put(uuid, field);
                    }
                }
            }
        }

    }

}
