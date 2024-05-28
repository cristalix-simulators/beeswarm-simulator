package org.matswuuu.item.craftable.usable.fieldboost;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.effect.Effect;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.field.Field;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class FieldEffectContainer extends EffectContainer {

    List<Field> fields;

    public FieldEffectContainer(Effect effect, List<Field> fields) {
        super(effect, null);
        this.fields = fields;
    }

}
