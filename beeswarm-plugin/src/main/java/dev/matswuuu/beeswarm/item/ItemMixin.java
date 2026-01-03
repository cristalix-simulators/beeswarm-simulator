package dev.matswuuu.beeswarm.item;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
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
        @JsonSubTypes.Type(value = InventoryItem.class, name = "inventory"),
        @JsonSubTypes.Type(value = Treat.class, name = "treat"),
        @JsonSubTypes.Type(value = Jelly.class, name = "jelly"),
        @JsonSubTypes.Type(value = Egg.class, name = "egg"),
        @JsonSubTypes.Type(value = CertainEgg.class, name = "certain-egg"),
        @JsonSubTypes.Type(value = StardustItem.class, name = "stardust"),
        @JsonSubTypes.Type(value = DonateBoosterItem.class, name = "donate-booster"),
        @JsonSubTypes.Type(value = DonateBoosterPackItem.class, name = "donate-booster-pack"),
        @JsonSubTypes.Type(value = StatBoosterItem.class, name = "stat-booster"),
        @JsonSubTypes.Type(value = DiceItem.class, name = "dice"),
        @JsonSubTypes.Type(value = Glitter.class, name = "glitter"),
        @JsonSubTypes.Type(value = NightBell.class, name = "night-bell"),
        @JsonSubTypes.Type(value = MicroConverter.class, name = "micro-converter"),
        @JsonSubTypes.Type(value = MagicBean.class, name = "magic-bean"),
        @JsonSubTypes.Type(value = JellyBeans.class, name = "jelly-beans"),
        @JsonSubTypes.Type(value = Gumdrops.class, name = "gumdrops"),
        @JsonSubTypes.Type(value = Tool.class, name = "tool"),
        @JsonSubTypes.Type(value = ServerSprinkler.class, name = "sprinkler"),
        @JsonSubTypes.Type(value = ArmorItem.class, name = "armor"),
        @JsonSubTypes.Type(value = StatItemModifier.class, name = "stat-modifier"),
        @JsonSubTypes.Type(value = LootboxItem.class, name = "lootbox"),
        @JsonSubTypes.Type(value = ModifierLootboxItem.class, name = "lootbox-modifier"),
        @JsonSubTypes.Type(value = Amulet.class, name = "amulet")
})
@JsonMixin(AbstractItem.class)
public abstract class ItemMixin {

}
