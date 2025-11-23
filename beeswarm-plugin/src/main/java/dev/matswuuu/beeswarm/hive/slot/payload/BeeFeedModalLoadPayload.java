package dev.matswuuu.beeswarm.hive.slot.payload;

import dev.matswuuu.beeswarm.data.entity.bee.BeeData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Builder;
import lombok.Value;

@JsonPayload
@Builder
@Value
public class BeeFeedModalLoadPayload {

    int beeIndex;
    BeeData beeData;
    boolean vip;
    String itemName;
    long totalItem;
    long treatBond;
    long giftedRequired;

}
