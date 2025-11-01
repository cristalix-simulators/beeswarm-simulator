package dev.matswuuu.beeswarm.item.modifier;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.egg.CertainEgg;
import dev.matswuuu.beeswarm.data.item.egg.Egg;
import dev.matswuuu.beeswarm.data.item.equipable.ArmorItem;
import dev.matswuuu.beeswarm.data.item.equipable.Tool;
import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterPackItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.StardustItem;
import dev.matswuuu.beeswarm.data.item.jelly.Jelly;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.definition.ItemModifierDefinition;
import dev.matswuuu.beeswarm.data.item.modifier.definition.StatItemModifierDefinition;
import dev.matswuuu.beeswarm.data.item.treat.Treat;
import dev.matswuuu.beeswarm.data.item.usable.*;
import dev.matswuuu.beeswarm.data.item.usable.field.DiceItem;
import dev.matswuuu.beeswarm.data.item.usable.field.Glitter;
import dev.matswuuu.beeswarm.data.item.usable.lootbox.LootboxItem;
import dev.matswuuu.beeswarm.data.item.usable.lootbox.ModifierLootboxItem;
import dev.matswuuu.beeswarm.item.special.jellybeans.JellyBeans;
import dev.matswuuu.beeswarm.item.sprinkler.ServerSprinkler;
import org.springframework.boot.jackson.JsonMixin;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = StatItemModifierDefinition.class, name = "stat")
})
@JsonMixin(ItemModifierDefinition.class)
public abstract class ItemModifierDefinitionMixin {

}
