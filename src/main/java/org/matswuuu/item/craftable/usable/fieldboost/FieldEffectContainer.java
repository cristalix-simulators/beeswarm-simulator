package org.matswuuu.item.craftable.usable.fieldboost;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.effect.Effect;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.field.Field;
import org.matswuuu.user.Stats;

import java.util.HashMap;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class FieldEffectContainer extends EffectContainer {
    Field field;

    public FieldEffectContainer(Effect effect, Field field) {
        super(effect);
        this.field = field;
    }
}
