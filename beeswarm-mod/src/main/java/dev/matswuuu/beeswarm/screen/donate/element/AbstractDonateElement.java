package dev.matswuuu.beeswarm.screen.donate.element;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.element.CarvedRectangle;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class AbstractDonateElement extends CarvedRectangle {

    String name;

    @NonFinal
    boolean bought;

    public AbstractDonateElement(String name, boolean bought) {
        this.name = name;
        this.bought = bought;
    }

}
