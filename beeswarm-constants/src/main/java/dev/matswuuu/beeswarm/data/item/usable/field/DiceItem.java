package dev.matswuuu.beeswarm.data.item.usable.field;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DiceItem extends FieldBoostItem {

    int fieldAmount;

    public DiceItem() {
        setEffectId("dice-boost");
    }

}
