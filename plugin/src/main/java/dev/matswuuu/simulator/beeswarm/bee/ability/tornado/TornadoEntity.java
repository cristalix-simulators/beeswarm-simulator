package dev.matswuuu.simulator.beeswarm.bee.ability.tornado;

import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.fakeentity.entity.SimpleFakeLivingEntity;
import dev.matswuuu.simulator.beeswarm.mob.config.BaseMobDefinition;
import dev.matswuuu.simulator.util.ModelDisplayUtils;
import dev.matswuuu.simulator.visual.display.model.EntityModelDisplay;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import org.bukkit.Location;

import java.util.UUID;

/**
 * The tornado of a collected {@link TornadoAbility}, drawn with its
 * {@link TornadoAbility#getTornadoModelDisplay() model}. Only its owner can see it. It does not move
 * on its own: {@link TornadoAbilityHandler} moves it every tick.
 */
class TornadoEntity extends SimpleFakeLivingEntity {

    TornadoEntity(FakeEntityAPI api, TornadoAbility ability, UUID ownerId, Location location) {
        super(api, BaseMobDefinition.requireType(ability.getEntityTypeId()), location);

        setVisibility(player -> ownerId.equals(player.getUniqueId()));
        setSilent(true);
        setNoAI(true);
        setNoGravity(true);
        setHeadYaw(location.getYaw());
        ModelDisplayUtils.applyModel(this, toEntityModelDisplay(ability.getTornadoModelDisplay()));
    }

    /**
     * The definition always builds the ability with an entity model display; a plain model display
     * is still drawn as an entity model with the default version NBT.
     */
    private static EntityModelDisplay toEntityModelDisplay(ModelDisplay modelDisplay) {
        if (modelDisplay instanceof EntityModelDisplay entityModelDisplay) return entityModelDisplay;

        EntityModelDisplay display = new EntityModelDisplay();
        display.setPath(modelDisplay.getPath());
        display.setTexturePath(modelDisplay.getTexturePath());
        display.setAnimation(modelDisplay.getAnimation());
        display.setScale(modelDisplay.getScale());
        return display;
    }

}
