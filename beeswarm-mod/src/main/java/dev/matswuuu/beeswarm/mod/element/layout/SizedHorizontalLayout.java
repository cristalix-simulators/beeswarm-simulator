package dev.matswuuu.beeswarm.mod.element.layout;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.math.V3;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SizedHorizontalLayout extends HorizontalLayout {

    V3 minSize = new V3();
    V3 maxSize = new V3(-1, -1);

    @Override
    public void rescale() {
        super.rescale();
        if (minSize == null) return;

        var x = Math.max(minSize.getX(), size.getX());
        if (maxSize.getX() > 0) x = Math.min(maxSize.getX(), x);
        var y = Math.max(minSize.getY(), size.getY());
        if (maxSize.getY() > 0) y = Math.min(maxSize.getY(), y);
        setSize(new V3(x, y));
    }

}
