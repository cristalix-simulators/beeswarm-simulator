package dev.matswuuu.beeswarm.hive.slot.payload;

import dev.matswuuu.beeswarm.data.entity.bee.BeeData;
import dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.List;

@JsonPayload
@Value
public class HiveSlotMenuOpenPayload {

    int beeIndex;
    BeeData beeData;
    BeeTypeData beeTypeData;
    List<AbstractItem> items;

}
