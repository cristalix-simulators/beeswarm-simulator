package dev.matswuuu.beeswarm.hive.slot.payload;

import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@BufferPayload
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BeeFeedModalRequestLoadPayload {

    int beeIndex;
    String itemName;

}
