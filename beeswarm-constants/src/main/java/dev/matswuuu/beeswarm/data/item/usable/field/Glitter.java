package dev.matswuuu.beeswarm.data.item.usable.field;

import lombok.ToString;

@ToString(callSuper = true)
public class Glitter extends FieldBoostItem {

    public Glitter() {
        setEffectId("glitter-boost");
    }

}
