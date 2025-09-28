package dev.matswuuu.beeswarm.payload.reward;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.Value;

import java.util.List;

@Value
public class OpenRewardMenuPayload {

    String title;
    long honey;
    List<AbstractItem> items;

}
