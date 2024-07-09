package org.matswuuu.structures.booster;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.item.craftable.usable.fieldboost.FieldBoostItem;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectService;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureService;
import org.matswuuu.user.data.User;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BoosterManager implements StructureExecutor<Booster> {

    BeeSwarmWorldService beeSwarmWorldService;
    StructureService structureService;
    BeeService beeService;
    FieldEffectService fieldEffectService;
    Map<String, Field> fields;

    public void initialize() {
//        for (var world : worldService.getWorlds()) {
//            var points = world.getMap().getBuildWorldState().getPoints().get("booster");
//            if (points == null) continue;
//
//            for (var point : points) {
//                var location = worldService.getLocation(world.getWorld(), point);
//                var color = Field.FieldColor.valueOf(point.getTag().toUpperCase());
//
//                structureManager.createStructure(new Booster(location, color));
//            }
//        }
    }

    @Override
    public boolean execute(User user, Booster structure) {
        var boosterColor = structure.getColor();
        var amount = beeService.countBees(user);
        var random = new Random();
        var filteredFields = fields.values().stream()
                .filter(f -> f.getFieldColor().equals(boosterColor) && (f.getBeesRequired() <= amount))
                .toList();

        var field = filteredFields.get(random.nextInt(filteredFields.size()));
        var boost = new FieldBoostItem("", "", "", Map.of(), boosterColor + "_booster", 60 * 15, 1, 1);
        fieldEffectService.execute(user, List.of(field), boost);

        return true;
    }

    @Override
    public Class<Booster> getStructureClass() {
        return Booster.class;
    }

}
