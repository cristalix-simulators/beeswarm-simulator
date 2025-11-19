package dev.matswuuu.beeswarm.data.effect.container;

import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FieldEffectContainer extends StackableEffectContainer {

    Map<String, Stat> fieldBuffs;
    String field;

    @Override
    public String getClassifier() {
        return "field";
    }

}
