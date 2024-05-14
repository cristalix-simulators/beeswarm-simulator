package org.matswuuu.item.shopitem.amulet;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.user.Stats;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class PreviewStarAmulet extends Amulet implements ShopItem {

    String amuletName;
    int giftedBeesRequired;

    public PreviewStarAmulet(String name, String localizedName, String description, String amuletType,
                             Map<Stats, Double> buffs, String amuletName, int giftedBeesRequired) {
        super(name, localizedName, description, amuletType, buffs);
        this.amuletName = amuletName;
        this.giftedBeesRequired = giftedBeesRequired;
    }

}
