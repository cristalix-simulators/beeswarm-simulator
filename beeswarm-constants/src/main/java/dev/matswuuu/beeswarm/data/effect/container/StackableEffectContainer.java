package dev.matswuuu.beeswarm.data.effect.container;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class StackableEffectContainer extends EffectContainer {

    int maxAmount;

    @Override
    public String getClassifier() {
        return "stackable";
    }

}
