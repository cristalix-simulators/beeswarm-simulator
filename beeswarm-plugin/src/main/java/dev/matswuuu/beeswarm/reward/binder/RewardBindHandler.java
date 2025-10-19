package dev.matswuuu.beeswarm.reward.binder;

import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import org.springframework.boot.context.properties.bind.AbstractBindHandler;
import org.springframework.boot.context.properties.bind.BindContext;
import org.springframework.boot.context.properties.bind.BindHandler;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.source.ConfigurationPropertyName;

public class RewardBindHandler extends AbstractBindHandler {

    public RewardBindHandler(BindHandler parent) {
        super(parent);
    }

    @Override
    public Object onSuccess(ConfigurationPropertyName name, Bindable<?> target, BindContext context, Object result) {
        if (result instanceof AbstractReward abstractReward) {
            var clazz = Reward.TYPE_MAP.get(abstractReward.getClazz());
            var r = context.getBinder().bind(name, Bindable.of(clazz));
            return r.get();
        }
        return super.onSuccess(name, target, context, result);
    }

}