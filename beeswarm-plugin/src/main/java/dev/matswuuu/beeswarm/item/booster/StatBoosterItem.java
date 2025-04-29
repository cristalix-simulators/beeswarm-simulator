package dev.matswuuu.beeswarm.item.booster;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.StatBooster;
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
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatBoosterItem extends BoosterItem {

    String buff;
    float value;

    @Override
    public Booster getBooster(UUID buyer) {
        return StatBooster.builder()
                .name(name)
                .type(type)
                .buyer(buyer)
                .endTime(duration.toMillis())
                .buff(buff)
                .value(value)
                .build();
    }

}
