package dev.matswuuu.simulator.beeswarm.flower.pattern.config;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.simulator.beeswarm.flower.pattern.RandomCollectPattern;
import dev.matswuuu.simulator.beeswarm.flower.pattern.StaticCollectPattern;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = StaticCollectPattern.class, name = StaticCollectPattern.TYPE),
        @JsonSubTypes.Type(value = RandomCollectPattern.class, name = RandomCollectPattern.TYPE)
})
public abstract class CollectPatternMixin {

}
