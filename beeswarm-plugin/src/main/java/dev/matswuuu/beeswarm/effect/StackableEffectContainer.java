package dev.matswuuu.beeswarm.effect;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StackableEffectContainer extends EffectContainer {

    @NonFinal
    int amount;

    public StackableEffectContainer(Effect effect, String texture) {
        super(effect, texture);
    }

}
