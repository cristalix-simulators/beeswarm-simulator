package dev.matswuuu.beeswarm.item.base.treat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Treat extends AbstractItem implements InventoryItem {

    int bond;

    public Treat(String name, int bond) {
        super(name);
        this.bond = bond;
        this.characteristics = List.of(I18n.of("beeswarm.bond", Utils.formatNumber(bond)));
    }

}
