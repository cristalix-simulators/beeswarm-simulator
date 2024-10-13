package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JellyBeans extends AbstractItem implements UsableItem {

    long beansAmount;
    List<Bean> beans;
    Bean sharingBonusBean;

}
