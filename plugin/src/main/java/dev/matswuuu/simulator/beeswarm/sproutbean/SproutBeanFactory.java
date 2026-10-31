package dev.matswuuu.simulator.beeswarm.sproutbean;

import dev.matswuuu.simulator.beeswarm.sproutbean.config.SproutBeanDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;

public class SproutBeanFactory implements GameObjectFactory<SproutBeanDefinition, SproutBean> {

    @Override
    public Class<?> getDefinitionType() {
        return SproutBeanDefinition.class;
    }

    @Override
    public SproutBean create(SproutBeanDefinition definition) {
        SproutBean sproutBean = new SproutBean();
        sproutBean.setName(definition.getName());
        sproutBean.setQuantity(new BigNumber(0));
        normalize(definition, sproutBean);
        return sproutBean;
    }

    @Override
    public void normalize(SproutBeanDefinition definition, SproutBean sproutBean) {
        if (definition.supports(sproutBean)) {
            sproutBean.setDisplayName(definition.getDisplayName());
            sproutBean.setDescription(definition.getDescription());
            sproutBean.setTextureDisplay(definition.getTextureDisplay());
            sproutBean.setRewards(definition.getRewards());
        }
    }

}
