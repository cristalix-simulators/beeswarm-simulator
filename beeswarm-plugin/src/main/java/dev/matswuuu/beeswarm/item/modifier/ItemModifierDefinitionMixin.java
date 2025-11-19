package dev.matswuuu.beeswarm.item.modifier;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.beeswarm.data.item.modifier.definition.ItemModifierDefinition;
import dev.matswuuu.beeswarm.data.item.modifier.definition.StatItemModifierDefinition;
import org.springframework.boot.jackson.JsonMixin;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = StatItemModifierDefinition.class, name = "stat")
})
@JsonMixin(ItemModifierDefinition.class)
public abstract class ItemModifierDefinitionMixin {

}
