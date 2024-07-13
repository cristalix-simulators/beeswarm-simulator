package org.matswuuu.item.special.jellybeans;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.effect.Effect;
import org.matswuuu.token.PublicToken;
import org.matswuuu.user.data.Stats;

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
