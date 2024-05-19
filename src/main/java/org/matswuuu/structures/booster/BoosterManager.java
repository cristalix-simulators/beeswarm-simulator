package org.matswuuu.structures.booster;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.craftable.usable.fieldboost.FieldBoostItem;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.world.WorldManager;

import java.util.HashMap;
import java.util.Random;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoosterManager implements InitializableManager {

    WorldManager worldManager;
    StructureManager structureManager;
    FieldManager fieldManager;
    BeeManager beeManager;
    FieldEffectManager fieldEffectManager;

    @Override
    public void initialize() {
        for (val world : worldManager.getWorlds()) {
            val points = world.map().getBuildWorldState().getPoints().get("booster");
            if (points == null) continue;

            for (val point : points) {
                val location = worldManager.getLocation(world.getWorld(), point);
                val color = Field.FieldColor.valueOf(point.getTag().toUpperCase());

                structureManager.createStructure(new Booster(location, color));
            }
        }
    }

    @EventHandler
    public void onUserPressStructure(UserPressStructureEvent event) {
        val structure = event.getStructure();
        if (!(structure instanceof Booster booster)) return;

        val user = event.getUser();
        user.setCooldown(structure.getUuid());

        val boosterColor = booster.getColor();
        val amount = beeManager.countBees(user);
        val random = new Random();
        val fields = fieldManager.getFields().values().stream()
                .filter(f -> f.getFieldColor().equals(boosterColor) && (f.getBeesRequired() <= amount))
                .toList();

        val field = fields.get(random.nextInt(fields.size()));
        val boost = new FieldBoostItem("", "", "", new HashMap<>(), 60 * 15, 1, 1);
        fieldEffectManager.execute(user, field, boost);
    }

}
