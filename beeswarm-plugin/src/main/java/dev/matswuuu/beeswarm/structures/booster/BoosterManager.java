package dev.matswuuu.beeswarm.structures.booster;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldEffectManager;
import dev.matswuuu.beeswarm.structures.StructureExecutor;
import dev.matswuuu.beeswarm.structures.StructureService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.game.world.GameWorldService;
import dev.matswuuu.game.world.data.GameWorld;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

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
