package dev.matswuuu.beeswarm.data.item.inventoriable;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.util.List;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class DonateBoosterPackItem extends AbstractItem {

    List<String> boosters;

}
