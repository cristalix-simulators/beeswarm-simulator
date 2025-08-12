package dev.matswuuu.beeswarm.hive.slot.payload;

import dev.matswuuu.beeswarm.data.bee.BeeData;
import dev.matswuuu.beeswarm.data.bee.BeeTypeData;
import dev.matswuuu.beeswarm.data.item.ItemData;
import lombok.Value;

import java.util.List;

@Value
public class HiveSlotMenuOpenPayload {

    int beeIndex;
    BeeData beeData;
    BeeTypeData beeTypeData;
    List<ItemData> items;

}
