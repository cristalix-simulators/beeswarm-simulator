package dev.matswuuu.beeswarm.element;

import dev.xdark.clientapi.opengl.GlStateManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.val;
import ru.cristalix.enginex.renderer.CarvedRectangleRender;
import ru.cristalix.enginex.renderer.SimpleDrawer;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MathUtil;

@SuperBuilder
@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class TemporalCarved extends CarvedRectangleBuilder {

    double start;
    double end;
    double progress = 1;
    Color secondOutlineColor = Palette.WHITE;

    public TemporalCarved(double carveSize, double outline) {
        setCarveSize(carveSize);
        setOutline(outline);
    }

    public TemporalCarved(double carveSize) {
        this(4, 2);
    }

    public TemporalCarved() {
        this(4);
    }

    public boolean isEnded() {
        return progress == 0;
    }

    public void setTime(long start, long end) {
        this.start = start;
        this.end = end;
        this.progress = 1;
    }

    public void setDuration(double duration) {
        val current = System.currentTimeMillis();
        setTime(current, (long) (current + duration));
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        super.render(partialTicks, mouseX, mouseY);
        val current = System.currentTimeMillis();
        val dif1 = end - start;
        val dif2 = end - (double) current;
        val needProgress = Math.min(Math.max(dif2 / dif1, 0), 1);
        progress = MathUtil.lerp(progress, needProgress, 0.45 * partialTicks);
    }

}
