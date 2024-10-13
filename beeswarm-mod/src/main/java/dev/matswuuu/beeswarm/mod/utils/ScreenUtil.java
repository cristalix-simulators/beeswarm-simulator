package dev.matswuuu.beeswarm.mod.utils;

import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

@UtilityClass
public class ScreenUtil {

    public V3 getScreenSize() {
        val resolution = Enginex.getClientApi().resolution();
        val minecraft = Enginex.getMinecraft();

        val scaledWidth = minecraft.getDisplayWidth();
        val scaledHeight = minecraft.getDisplayHeight();
        var scaleFactor = 0D;

        while (scaledWidth - (1920 * scaleFactor) >= 480 && scaledHeight - (1080 * scaleFactor) >= 270)
            scaleFactor += 0.25;

        if (scaleFactor < 1) scaleFactor += 0.25;

        val scale = new V3(scaleFactor, scaleFactor, scaleFactor)
                .divide(resolution.getScaleFactor());

        val x = resolution.getScaledWidth_double() * (1 / scale.getX());
        val y = resolution.getScaledHeight_double() * (1 / scale.getY());
        return new V3(x, y);
    }

}
