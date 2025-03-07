package dev.matswuuu.beeswarm.item.shopitem.tool;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.item.Equipable;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.data.Equipment;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Material;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Tool extends AbstractShopItem implements Equipable {

    String pattern;
    long cooldown;
    @Builder.Default
    Field.FlowerColor color = Field.FlowerColor.ANY;

    public static abstract class ToolBuilder<C extends Tool, B extends ToolBuilder<C, B>>
            extends AbstractShopItem.AbstractShopItemBuilder<C, B> {

        public ToolBuilder() {
            super.part(Equipment.TOOL);
        }

        public ToolBuilder<C, B> cooldown(double cooldown) {
            this.cooldown = (long) (cooldown * 1_000);
            return self();
        }

    }

}
