package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityService;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BeeFactory implements GameObjectFactory<BeeDefinition, Bee> {

    private final BeeAbilityService beeAbilityService;

    @Override
    public Class<?> getDefinitionType() {
        return BeeDefinition.class;
    }

    @Override
    public Bee create(BeeDefinition definition) {
        return create(definition, null);
    }

    @Override
    public Bee create(BeeDefinition definition, SimulatorPlayer simulatorPlayer) {
        Bee bee = new Bee();
        bee.setName(definition.getName());
        bee.setXp(BigNumber.ZERO);
        bee.setLevel(1);
        normalize(definition, bee);
        return bee;
    }

    @Override
    public void normalize(BeeDefinition definition, Bee bee) {
        if (definition.supports(bee)) {
            bee.setDisplayName(definition.getDisplayName());
            bee.setModelDisplay(definition.getModelDisplay());
            bee.setGatherAnimation(definition.getGatherAnimation());
            bee.setConversionAnimation(definition.getConversionAnimation());
            bee.setConversionAnimationDuration(definition.getConversionAnimationDuration());
            bee.setAttackAnimation(definition.getAttackAnimation());
            bee.setAttackAnimationDuration(definition.getAttackAnimationDuration());
            bee.setRarity(definition.getRarity());
            bee.setColor(definition.getColor());
            bee.setGatherAmount(definition.getGatherAmount());
            bee.setConversionAmount(definition.getConversionAmount());
            bee.setDamage(definition.getDamage());
            bee.setAbilities(definition.getAbilities().stream()
                    .flatMap(properties -> beeAbilityService
                            .getDefinition(properties.getName())
                            .map(abilityDefinition -> abilityDefinition.build(properties))
                            .stream())
                    .toList());
        }
    }

}
