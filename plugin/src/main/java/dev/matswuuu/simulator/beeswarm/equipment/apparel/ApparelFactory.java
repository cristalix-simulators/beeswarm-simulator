package dev.matswuuu.simulator.beeswarm.equipment.apparel;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentFactory;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.config.ApparelDefinition;
import dev.matswuuu.simulator.stat.StatService;

public class ApparelFactory extends EquipmentFactory<ApparelDefinition, Apparel> {

    public ApparelFactory(StatService statService) {
        super(statService);
    }

    @Override
    public Class<?> getDefinitionType() {
        return ApparelDefinition.class;
    }

    @Override
    protected Apparel newEquipment() {
        return new Apparel();
    }

    @Override
    public void normalize(ApparelDefinition definition, Apparel apparel) {
        super.normalize(definition, apparel);
        if (definition.supports(apparel)) {
            apparel.setEquipmentType(definition.getEquipmentType());
        }
    }

}
