package dev.matswuuu.beeswarm.structure.booster;

import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldEffectManager;
import dev.matswuuu.beeswarm.structure.StructureManager;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerPressBoosterListener implements Listener {

    GameWorldService gameWorldService;
    StructureManager structureManager;
    FieldService fieldService;
    FieldEffectManager fieldEffectManager;

    @PostConstruct
    public void init() {
        for (var e : gameWorldService.getAllPoints("booster").entrySet()) {
            var point = e.getKey();
            var v3 = point.getV3();
            var location = new Location(e.getValue().getWorld(), v3.getX(), v3.getY(), v3.getZ());
            var color = Field.FieldColor.valueOf(point.getTag().toUpperCase());

            structureManager.createStructure(new Booster(location, color));
        }
    }

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<Booster> event) {
        var user = event.getGamePlayer();
        var structure = event.getStructure();
        var boosterColor = structure.getColor();
        var beesAmount = ObjectUtils.countNotNull(user.getBees());

        var field = fieldService.getRandomField(boosterColor, beesAmount);
        var boost = FieldBoostItem.builder()
                .effectId("booster-" + boosterColor)
                .duration(60 * 15)
                .percent(1)
                .build();
        fieldEffectManager.execute(user, List.of(field), boost);
    }

}
