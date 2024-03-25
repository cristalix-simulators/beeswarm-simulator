package org.matswuuu.entity;

import dev.xdark.clientapi.entity.Entity;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.checkerframework.checker.units.qual.A;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
@AllArgsConstructor
public abstract class AbstractEntity {
    final UUID uuid;
    final double speed;
    Entity entity;
}
