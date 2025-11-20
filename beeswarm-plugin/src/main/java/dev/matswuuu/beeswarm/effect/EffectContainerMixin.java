package dev.matswuuu.beeswarm.effect;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.beeswarm.data.effect.FieldEffect;
import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.hive.bee.ability.bearmorph.MorphingBearEffectContainer;
import org.springframework.boot.jackson.JsonMixin;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type",
        defaultImpl = EffectContainer.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = StackableEffectContainer.class, name = "stackable"),
        @JsonSubTypes.Type(value = FieldEffectContainer.class, name = "field"),
        @JsonSubTypes.Type(value = MorphingBearEffectContainer.class, name = "stackable")
})
@JsonMixin(EffectContainer.class)
public class EffectContainerMixin {
}
