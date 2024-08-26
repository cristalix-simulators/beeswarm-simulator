package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mob.AbstractMob;
import dev.matswuuu.beeswarm.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractItem {

    final String name;

    String localizedName;
    String inventoryLocalizedName;
    String description;
    @Builder.Default
    List<String> characteristics = List.of();

    long amount;

    protected AbstractItem(AbstractItemBuilder<?, ?> builder) {
        this.name = builder.name;
        this.localizedName = builder.localizedName;
        this.inventoryLocalizedName = builder.inventoryLocalizedName;
        this.description = builder.description;

        if (builder.characteristics$set) characteristics = builder.characteristics$value;
        else characteristics = $default$characteristics();
    }

    public static abstract class AbstractItemBuilder<C extends AbstractItem, B extends AbstractItemBuilder<C, B>> {

        public B name(String name) {
            this.name = name;
            this.localizedName = ItemUtil.getLocalizedName(name);
            this.inventoryLocalizedName = ItemUtil.getInventoryLocalizedName(name);
            this.description = ItemUtil.getDescription(name);
            return self();
        }

    }

}
