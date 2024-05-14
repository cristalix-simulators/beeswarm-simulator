package org.matswuuu.structures.singleshop.amuletshop.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class AmuletShop extends Structure {
    String item;
    String priceItem;
    int amount;

    public AmuletShop(V3 loc, String item, String priceItem, int amount) {
        super("", loc, 5, TimeUnit.SECONDS);
        this.item = item;
        this.priceItem = priceItem;
        this.amount = amount;
    }

}
