package dev.matswuuu.beeswarm.reward.binder;

import dev.matswuuu.beeswarm.reward.configuration.AbstractReward;
import dev.matswuuu.beeswarm.reward.configuration.P13nReward;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.bind.AbstractBindHandler;
import org.springframework.boot.context.properties.bind.BindContext;
import org.springframework.boot.context.properties.bind.BindHandler;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.source.ConfigurationPropertyName;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RewardBindHandler extends AbstractBindHandler {

    Map<String, Class<? extends AbstractReward>> classMap = new HashMap<>();

    public RewardBindHandler(BindHandler parent) {
        super(parent);

        classMap.put("default", Reward.class);
        classMap.put("p13n", P13nReward.class);
    }

    @Override
    public Object onSuccess(ConfigurationPropertyName name, Bindable<?> target, BindContext context, Object result) {
        if (result instanceof AbstractReward abstractReward) {
            var clazz = classMap.get(abstractReward.getClazz());
            var r = context.getBinder().bind(name, Bindable.of(clazz));
            return r.get();
        }
        return super.onSuccess(name, target, context, result);
    }

}