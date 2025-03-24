package dev.matswuuu.beeswarm.mod.screen.shop.configuration;

import dev.matswuuu.beeswarm.mod.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.screen.shop.AbstractShop;
import dev.matswuuu.beeswarm.mod.screen.shop.small.SingleItemElement;
import dev.matswuuu.beeswarm.mod.screen.shop.small.SmallShop;
import dev.matswuuu.beeswarm.shop.configuration.TicketShop;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClientTicketShop extends SmallShop implements TicketShop {

    long start;
    long step;

    @NonFinal
    long purchased;

    public ClientTicketShop(String name, SingleItemElement item,
                            long start, long step) {
        super(name, item);
        this.start = start;
        this.step = step;
    }

    @Override
    public long getStart() {
        return start;
    }

    @Override
    public long getStep() {
        return step;
    }

}
