package dev.matswuuu.beeswarm.badge.payload;

import dev.matswuuu.beeswarm.data.badge.BadgeData;
import lombok.Value;

import java.util.List;

@Value
public class BadgeMenuOpenPayload {

    List<BadgeData> badges;

}
