package dev.matswuuu.beeswarm.mod.element.layout;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.V3;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SizedVerticalLayout extends VerticalLayout {

    V3 minSize = new V3();

    @Override
    public void rescale() {
        super.rescale();
        if (minSize == null) return;

        val x = Math.max(minSize.getX(), size.getX());
        val y = Math.max(minSize.getY(), size.getY());
        setSize(new V3(x, y));
    }

}
