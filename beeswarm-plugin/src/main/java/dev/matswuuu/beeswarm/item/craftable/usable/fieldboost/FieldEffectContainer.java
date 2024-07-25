package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldEffectContainer extends EffectContainer {

    Collection<Field> fields;

    public FieldEffectContainer(Effect effect, Collection<Field> fields) {
        super(fields.stream().map(f -> f.getName() + "_field").toList(), effect);
        this.fields = fields;
    }

}
