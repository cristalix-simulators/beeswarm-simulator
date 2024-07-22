package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.token.PublicToken;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeanEffect extends PublicToken implements Effect {

    String effectName;
    Map<Stats, Double> buffs;
    double duration = 30;
    int max = 1;
    UUID ownerUuid;

    public BeanEffect(Bean bean, UUID ownerUuid) {
        super(bean.getName(), 5, TimeUnit.SECONDS);
        this.buffs = bean.getBuffs();
        this.effectName = name;
        this.ownerUuid = ownerUuid;
    }

}
