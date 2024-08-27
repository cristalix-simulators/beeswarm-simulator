package dev.matswuuu.beeswarm.event.screen.shop;

import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BuyItemEvent extends AbstractEvent {

    String itemName;

}
