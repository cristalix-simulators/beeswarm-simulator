package dev.matswuuu.beeswarm.mod.event.bee.ability;

import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.EqualsAndHashCode;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
public class BeeAbilityActivateEvent extends AbstractEvent {

    String ability;
    AdvancedByteBuf data;

}
