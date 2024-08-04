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

    long beansAmount;
    Set<Bean> beans;
    Bean sharingBonusBean;

    public JellyBeans(String name, int beansAmount,
                      Set<Bean> beans, Bean sharingBonusBean) {
        super(name);
        this.beansAmount = beansAmount;
        this.beans = beans;
        this.sharingBonusBean = sharingBonusBean;
    }

}
