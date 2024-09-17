package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.effect.StackableEffect;
import dev.matswuuu.beeswarm.entity.token.EntityPublicToken;
import dev.matswuuu.beeswarm.entity.token.PublicToken;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeanEffect extends PublicToken<EntityPublicToken> implements StackableEffect {

    String localizedName = I18N.BEESWARM_ITEM_JELLYBEAN_INVENTORY_LOCALIZED_NAME;
    double duration = 30;
    int maxAmount = 3;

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

}
