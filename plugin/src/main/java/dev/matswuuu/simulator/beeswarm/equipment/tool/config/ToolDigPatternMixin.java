package dev.matswuuu.simulator.beeswarm.equipment.tool.config;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.simulator.beeswarm.equipment.tool.StaticToolDigPattern;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = StaticToolDigPattern.class, name = StaticToolDigPattern.TYPE)
})
public abstract class ToolDigPatternMixin {

}
