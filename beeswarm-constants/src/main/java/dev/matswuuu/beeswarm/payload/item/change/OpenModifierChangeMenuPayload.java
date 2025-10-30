package dev.matswuuu.beeswarm.payload.item.change;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import lombok.Value;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Value
public class OpenModifierChangeMenuPayload {

    Collection<ItemModifier> modifiers;
    Map<ModifierRarity, Collection<AbstractItem>> rewards;

}
