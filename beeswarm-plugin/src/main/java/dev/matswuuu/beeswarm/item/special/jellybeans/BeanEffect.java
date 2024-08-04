package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.StackableEffect;
import dev.matswuuu.beeswarm.token.PublicToken;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeanEffect extends PublicToken implements StackableEffect {

    Map<Stats, Double> buffs;
    UUID ownerUuid;

    public BeanEffect(Bean bean, UUID ownerUuid) {
        super(bean.getName(), 5, TimeUnit.SECONDS);
        this.buffs = bean.getBuffs();
        this.ownerUuid = ownerUuid;
    }

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }

    @Override
    public double getDuration() {
        return 30;
    }

    @Override
    public int getMaxAmount() {
        return 3;
    }

}
