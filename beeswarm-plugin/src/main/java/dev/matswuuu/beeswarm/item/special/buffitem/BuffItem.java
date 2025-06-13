package dev.matswuuu.beeswarm.item.special.buffitem;

import dev.matswuuu.beeswarm.effect.StackableEffect;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuffItem extends AbstractItem implements RepeatableUsableItem, StackableEffect {

    Map<String, Float> buffs;
    double duration;
    int maxAmount = 1;

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }

}
