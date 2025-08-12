package dev.matswuuu.beeswarm.chat.payload;

import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@BufferPayload
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MergeChatPayload {

    boolean merge;

}
