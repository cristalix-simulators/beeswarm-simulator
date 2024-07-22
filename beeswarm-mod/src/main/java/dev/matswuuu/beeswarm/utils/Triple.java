package dev.matswuuu.beeswarm.utils;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class Triple<A, B, C> {

    A first;
    B second;
    C third;

}
