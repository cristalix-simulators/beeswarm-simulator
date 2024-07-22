package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JellyBeans extends AbstractItem implements UsableItem {

    int amount;
    Set<Bean> beans;
    Bean sharingBonusBean;

    public JellyBeans(String name, String localizedName, String description, int amount,
                      Set<Bean> beans, Bean sharingBonusBean) {
        super(name, localizedName, description);
        this.amount = amount;
        this.beans = beans;
        this.sharingBonusBean = sharingBonusBean;
    }

}
