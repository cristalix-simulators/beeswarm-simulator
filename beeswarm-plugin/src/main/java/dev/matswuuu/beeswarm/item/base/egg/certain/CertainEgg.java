package dev.matswuuu.beeswarm.item.base.egg.certain;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import ru.cristalix.core.i18n.I18n;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CertainEgg extends AbstractItem implements InventoryItem {

    String beeType;

    @Override
    public InventoryItem.Category getCategory() {
        return Category.EGG;
    }

}
