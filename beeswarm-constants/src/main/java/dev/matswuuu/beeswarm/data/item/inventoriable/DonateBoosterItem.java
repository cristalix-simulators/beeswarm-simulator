package dev.matswuuu.beeswarm.data.item.inventoriable;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.usable.UsableItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.time.Duration;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class DonateBoosterItem extends AbstractItem implements UsableItem {

    String range;
    Duration duration;
    String buff;
    float value;

}
