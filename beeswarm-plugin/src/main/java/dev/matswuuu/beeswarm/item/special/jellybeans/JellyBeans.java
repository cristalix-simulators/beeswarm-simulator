package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.usable.UsableItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class JellyBeans extends AbstractItem implements UsableItem {

    long beansAmount;
    List<Bean> beans;
    Bean sharingBonusBean;

}
