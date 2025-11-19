package dev.matswuuu.beeswarm.payload.item.modifier;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import lombok.Value;

import java.util.Collection;
import java.util.Set;

@Value
public class OpenItemModifierUpgradeModalPayload {

    Collection<AbstractItem> upgradeItems;
    Set<String> enoughItems;
    long upgradeHoney;
    boolean canUpgrade;
    ItemModifier modifier;

}
