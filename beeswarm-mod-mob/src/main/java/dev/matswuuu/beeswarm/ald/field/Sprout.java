package dev.matswuuu.beeswarm.ald.field;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprout {

    TextInfo textInfo;
    InfoNotice<?> notice;
    String field;
    UUID id;
    int health;
    long timeRemove;

}
