package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldEffectContainer extends EffectContainer {

    List<Field> fields;

    public FieldEffectContainer(Effect effect, List<Field> fields) {
        super(effect, null);
        this.fields = fields;
    }

}
