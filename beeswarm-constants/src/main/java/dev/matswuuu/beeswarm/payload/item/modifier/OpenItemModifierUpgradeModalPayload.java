package dev.matswuuu.beeswarm.payload.item.modifier;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import lombok.Value;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

@Value
public class OpenItemModifierUpgradeModalPayload {

    Collection<AbstractItem> upgradeItems;
    long upgradeHoney;
    boolean canUpgrade;
    ItemModifier modifier;

}
