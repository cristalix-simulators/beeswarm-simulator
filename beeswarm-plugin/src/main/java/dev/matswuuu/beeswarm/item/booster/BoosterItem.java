package dev.matswuuu.beeswarm.item.booster;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.time.Duration;
import java.util.UUID;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class BoosterItem extends AbstractItem implements UsableItem {

    Booster.Type type;
    Duration duration;
    String buff;
    float value;

}
