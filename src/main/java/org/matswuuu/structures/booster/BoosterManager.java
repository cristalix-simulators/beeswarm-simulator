package org.matswuuu.structures.booster;

import dev.matswuuu.game.world.GameWorldService;
import dev.matswuuu.game.world.data.GameWorld;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldService;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.item.craftable.usable.fieldboost.FieldBoostItem;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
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

    GameWorldService gameWorldService;
    StructureService structureService;
    BeeService beeService;
    FieldService fieldService;
    FieldEffectManager fieldEffectManager;

    public void initialize() {
        for (var e : gameWorldService.getAllPoints("booster").entrySet()) {
            var point = e.getKey();
            var v3 = point.getV3();
            var location = new Location(e.getValue().getWorld(), v3.getX(), v3.getY(), v3.getZ());
            var color = Field.FieldColor.valueOf(point.getTag().toUpperCase());

            structureService.createStructure(new Booster(location, color));
        }
    }

    @Override
    public boolean execute(User user, Booster structure) {
        var boosterColor = structure.getColor();
        var amount = beeService.countBees(user);

        var field = fieldService.getRandomField(boosterColor, amount);
        var boost = new FieldBoostItem("", "", "", Map.of(), boosterColor + "_booster", 60 * 15, 1, 1);
        fieldEffectManager.execute(user, List.of(field), boost);

        return true;
    }

    @Override
    public Class<Booster> getStructureClass() {
        return Booster.class;
    }

}
