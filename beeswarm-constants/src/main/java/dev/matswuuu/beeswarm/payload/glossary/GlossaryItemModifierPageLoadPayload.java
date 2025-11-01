package dev.matswuuu.beeswarm.payload.glossary;

import dev.matswuuu.beeswarm.data.item.modifier.definition.ItemModifierDefinition;
import lombok.Value;

import java.util.Collection;
import java.util.Set;

@Value
public class GlossaryItemModifierPageLoadPayload {

    String pageName;
    Collection<? extends ItemModifierDefinition> modifiers;

}
