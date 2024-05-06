package org.matswuuu.field;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import net.minecraft.server.v1_12_R1.BlockPosition;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.AbstractManager;
import org.matswuuu.bear.Quest;
import org.matswuuu.event.player.UserCollectPollenEvent;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;

import java.util.*;

import static org.matswuuu.bear.Quest.Requirement.*;

@Getter
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class FieldManager implements AbstractManager {

    Map<String, Field> fields = new HashMap<>();
    WorldsManager worldsManager;

    @Override
    public void initialize() {
        AbstractManager.super.initialize();

        List<Field> fieldsList = GsonUtility.getGsonList("fields.json");
        for (val field : fieldsList)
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

    public Field getField(User user) {
        val player = user.getPlayer();
        val loc = player.getLocation().clone().subtract(0, 1, 0);

        return getField(loc.getBlock());
    }

    public boolean isUserOnField(User user) {
        val player = user.getPlayer();
        val field = getField(user);

        if (field == null) {
            Anime.killboardMessage(player, "beeswarm.field.notification");
            return true;
        }

        return false;
    }

    public void addPollen(User user, FlowerBlock fb, double collected) {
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
            default -> throw new RuntimeException();
        }

        val field = getField(fb);
        val fieldBoostPercent = field.getBoostPercent().get(user.getUuid());
        val percent = fieldBoostPercent == null ? 1 : fieldBoostPercent + 1;

        var pollen = (collected + fb.getValue()) * stats.get(Stats.POLLEN) * stats.get(colorPollen) * percent;
        new UserCollectPollenEvent(user, pollen).callEvent();

        val userPollen = user.getPollen();
        val userCapacity = user.getCapacity();
        if (userPollen + pollen > userCapacity) {
            user.setPollen(userCapacity);
            Anime.killboardMessage(user.getPlayer(), "beeswarm.field.backpackisfull");
            return;
        }

        val fieldName = field.getName();
        user.complete(fieldRequirementColorPollen, Map.of(fieldName, pollen));
        user.complete(COLLECT_ANY_POLLEN_FROM_FIELD, Map.of(fieldName, pollen));
        user.complete(COLLECT_ANY_POLLEN, Map.of("", pollen));
        user.complete(requirementColorPollen, Map.of("", pollen));

        if (fb.isInfinity()) {
            user.changeHoneyAmount((long) pollen);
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

        user.changeHoneyAmount(honey);
        user.changePollenAmount(pollen);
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
