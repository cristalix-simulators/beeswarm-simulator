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
import org.matswuuu.bear.Quest;
import org.matswuuu.events.PlayerCollectPollenEvent;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;

import java.util.*;

import static org.matswuuu.bear.Quest.Requirement.*;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class FieldManager {
    WorldsManager worldsManager;
    Map<String, Field> fields = new HashMap<>();

    @Inject
    public FieldManager(WorldsManager worldsManager) {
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

            area.add(new FlowerBlock(world, x, y, z, color, value,
                    field.getFieldColor() == Field.FieldColor.INFINITY));

            val nmsWorld = ((CraftWorld) world).getHandle();
            val bp = new BlockPosition(x, y, z);
            val ibd = net.minecraft.server.v1_12_R1.Block.getByCombinedId(35 + (color.getIds()[value] << 12));

            nmsWorld.setTypeAndData(bp, ibd, 2);
        }

        return area;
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
        throw new RuntimeException("should not get here");
    }


    public Location getMid(Block block) {
        val field = getField(block);
        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        val x = (pos1[0] + pos2[0]) / 2;
        val z = (pos1[2] + pos2[2]) / 2;

        val world = worldsManager.getWorld(
                field.getWorld()).getWorld();

        return new Location(world, x, pos1[1], z);
    }

    public Location getMid(Field field) {
        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        val x = (pos1[0] + pos2[0]) / 2;
        val z = (pos1[2] + pos2[2]) / 2;

        val world = worldsManager.getWorld(
                field.getWorld()).getWorld();

        return new Location(world, x, pos1[1], z);
    }

    public void addPollen(Player player, FlowerBlock fb, double collected) {
        User user = player.getBungeePlayer();
        val fbColor = fb.getColor();
        val stats = user.getStats();

        Stats colorPollen;
        Stats instantColorPollen;
        Quest.Requirement fieldRequirementColorPollen;
        Quest.Requirement requirementColorPollen;
        switch (fbColor) {
            case RED -> {
                colorPollen = Stats.RED_POLLEN;
                instantColorPollen = Stats.INSTANT_RED_CONVERSION;
                fieldRequirementColorPollen = COLLECT_RED_POLLEN_FROM_FIELD;
                requirementColorPollen = COLLECT_RED_POLLEN;
            }
            case BLUE -> {
                colorPollen = Stats.BLUE_POLLEN;
                instantColorPollen = Stats.INSTANT_BLUE_CONVERSION;
                fieldRequirementColorPollen = COLLECT_BLUE_POLLEN_FROM_FIELD;
                requirementColorPollen = COLLECT_BLUE_POLLEN;
            }
            case WHITE -> {
                colorPollen = Stats.WHITE_POLLEN;
                instantColorPollen = Stats.INSTANT_WHITE_CONVERSION;
                fieldRequirementColorPollen = COLLECT_WHITE_POLLEN_FROM_FIELD;
                requirementColorPollen = COLLECT_WHITE_POLLEN;
            }
            default -> throw new RuntimeException("should not get here");
        }

        val field = getField(fb);
        val fieldBoostPercent = field.getBoostPercent().get(player.getUniqueId());
        val percent = fieldBoostPercent == null ? 1 : fieldBoostPercent + 1;

        double pollen = collected + fb.getValue() * stats.get(Stats.POLLEN) * stats.get(colorPollen) * percent;
        new PlayerCollectPollenEvent(player, pollen).callEvent();

        val fieldName = field.getName();
        user.complete(fieldRequirementColorPollen, Map.of(fieldName, pollen));
        user.complete(COLLECT_ANY_POLLEN_FROM_FIELD, Map.of(fieldName, pollen));
        user.complete(COLLECT_ANY_POLLEN, Map.of("", pollen));
        user.complete(requirementColorPollen, Map.of("", pollen));

        if (fb.isInfinity()) {
            user.changeHoneyAmount((long) pollen);
            return;
        }

        val userPollen = user.getPollen();
        val userCapacity = user.getCapacity();
        if (userPollen + pollen > userCapacity) {
            user.setPollen(userCapacity);
            Anime.killboardMessage(user.getPlayer(), "beeswarm.field.backpackisfull");
            return;
        }

        double honey = 0;
        if (fb.getGoo() != 0) {
            honey += pollen * (0.4 + stats.get(Stats.GOO));

            user.complete(COLLECT_GOO_FROM_FIELD, Map.of(field.getName(), pollen));
            user.complete(COLLECT_GOO, Map.of("", pollen));
        }

        double instantHoney = pollen * stats.get(Stats.INSTANT_CONVERSION);
        honey += instantHoney;
        pollen -= instantHoney;

        instantHoney = pollen * stats.get(instantColorPollen);
        honey += instantHoney;
        pollen -= instantHoney;

        instantHoney = pollen * stats.get(Stats.GOO_CONVERSION);
        honey += instantHoney;
        pollen -= instantHoney;

        honey *= stats.get(Stats.HONEY_PER_POLLEN);

        user.changeHoneyAmount((long) honey);
        user.changePollenAmount((long) pollen);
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
