package org.matswuuu.item.amulet;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.user.Stats;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Amulet extends AbstractItem {

    String amuletType;
    Map<Stats, Double> buffs;

    public Amulet(String name, String localizedName, String description, String amuletType,
                  Map<Stats, Double> buffs) {
        super(name, localizedName, description);
        this.amuletType = amuletType;
        this.buffs = buffs;
    }

}
