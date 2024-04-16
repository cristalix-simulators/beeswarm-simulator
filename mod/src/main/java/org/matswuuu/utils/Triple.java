package org.matswuuu.utils;

import lombok.*;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
@AllArgsConstructor
public class Triple<A, B, C> {
    A first;
    B second;
    C third;
}
