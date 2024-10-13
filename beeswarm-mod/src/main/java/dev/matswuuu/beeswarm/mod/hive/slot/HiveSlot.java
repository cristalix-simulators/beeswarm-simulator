package dev.matswuuu.beeswarm.mod.hive.slot;

import ru.cristalix.enginex.util.math.V3;
import dev.xdark.clientapi.entity.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlot {

    V3 mid;

    @NonFinal
    Entity entity;

}
