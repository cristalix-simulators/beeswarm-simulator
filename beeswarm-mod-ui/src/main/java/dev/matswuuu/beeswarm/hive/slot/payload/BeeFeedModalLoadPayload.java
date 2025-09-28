package dev.matswuuu.beeswarm.hive.slot.payload;

import dev.matswuuu.beeswarm.data.entity.bee.BeeData;
import lombok.Value;

@Value
public class BeeFeedModalLoadPayload {

    int beeIndex;
    BeeData beeData;
    boolean vip;
    String itemName;
    long totalItem;
    int treatBond;
    long giftedRequired;

}
