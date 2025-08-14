package dev.matswuuu.beeswarm.badge.payload;

import dev.matswuuu.beeswarm.data.badge.BadgeData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.List;

@JsonPayload
@Value
public class BadgeMenuOpenPayload {

    List<BadgeData> badges;

}
