package org.matswuuu.structures.booster;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.item.craftable.usable.fieldboost.FieldBoostItem;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.structures.RequiredStructure;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.User;
import org.matswuuu.world.WorldService;

import java.util.List;
import java.util.Map;
import java.util.Random;

@RequiredStructure(clazz = Booster.class)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoosterManager implements StructureExecutor<Booster> {

    WorldService worldService;
    StructureManager structureManager;
    FieldManager fieldManager;
    BeeManager beeManager;
    FieldEffectManager fieldEffectManager;

    @Override
    public void initialize() {
        for (val world : worldService.getWorlds()) {
            val points = world.getMap().getBuildWorldState().getPoints().get("booster");
            if (points == null) continue;

            for (val point : points) {
                val location = worldService.getLocation(world.getWorld(), point);
                val color = Field.FieldColor.valueOf(point.getTag().toUpperCase());

                structureManager.createStructure(new Booster(location, color));
            }
        }
    }

    @Override
    public boolean execute(User user, Booster structure) {
        val boosterColor = structure.getColor();
        val amount = beeManager.countBees(user);
        val random = new Random();
        val fields = fieldManager.getFields().values().stream()
                .filter(f -> f.getFieldColor().equals(boosterColor) && (f.getBeesRequired() <= amount))
                .toList();

        val field = fields.get(random.nextInt(fields.size()));
        val boost = new FieldBoostItem("", "", "", Map.of(), boosterColor + "_booster", 60 * 15, 1, 1);
        fieldEffectManager.execute(user, List.of(field), boost);

        return true;
    }

}
