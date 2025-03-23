package dev.matswuuu.beeswarm.mod.element.layout;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.math.V3;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SizedHorizontalLayout extends HorizontalLayout {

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
