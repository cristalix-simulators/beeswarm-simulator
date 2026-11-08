package dev.matswuuu.simulator.beeswarm.buff;

import dev.matswuuu.simulator.element.CompoundDisplay;
import dev.matswuuu.simulator.element.tooltip.Tooltip;
import dev.matswuuu.simulator.util.TimeUtils;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * One active buff: its icon, its stacks, a clock sweep that shades the elapsed part of the tile, and
 * an outline that goes from green to red as the buff runs out. A buff that does not run out on its own
 * stays green and unshaded. Hovering it shows its name, stats and time left.
 */
public class BuffHudElement extends CarvedRectangle {

    private static final V3 SIZE = new V3(44, 44);
    private static final V3 ICON_SIZE = new V3(32, 32);
    private static final double OUTLINE = 2;
    private static final String CLOCK = "\uE0C4 ";

    private final CompoundDisplay icon;
    private final ClockSweepElement clockSweep;
    private final Text stacksText;

    private BuffHudPayload.Entry entry;
    /**
     * The client's epoch millis the buff ends at, or {@code 0} if it does not run out on its own.
     */
    private long expireTime;
    private double progress = 1;

    public BuffHudElement() {
        this.icon = new CompoundDisplay()
                .setSize(ICON_SIZE)
                .setOriginAndAlign(Relative.CENTER);
        this.clockSweep = new ClockSweepElement()
                .setSize(new V3(SIZE.getX() - OUTLINE * 2, SIZE.getY() - OUTLINE * 2))
                .setOriginAndAlign(Relative.CENTER);
        this.stacksText = new Text()
                .setPos(new V3(2, 2))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        setCarveSize(2);
        setOutline(OUTLINE);
        setSize(SIZE);
        setColor(Palette.BLACK_62);
        addChild(icon, clockSweep, stacksText);
        Tooltip.add(this, this::updateTooltip);
    }

    /**
     * @param clockOffset the server's clock minus the client's, in millis
     */
    public void update(BuffHudPayload.Entry entry, long clockOffset) {
        BuffHudPayload.Entry previous = this.entry;
        this.entry = entry;

        if (previous == null || !Objects.equals(previous.getDisplay(), entry.getDisplay())) {
            icon.apply(entry.getDisplay());
        }
        stacksText.setValue(entry.getStacks() > 1 ? String.valueOf(entry.getStacks()) : "");

        if (previous == null || previous.getExpireTime() != entry.getExpireTime()) {
            expireTime = entry.getExpireTime() == 0 ? 0 : entry.getExpireTime() - clockOffset;
            progress = 1;
        }
    }

    private void updateTooltip() {
        if (entry == null) return;

        String timeLeft = "";
        if (expireTime != 0) {
            long millis = Math.max(1_000, expireTime - System.currentTimeMillis());
            timeLeft = CLOCK + TimeUtils.formatDuration(TimeUnit.MILLISECONDS, millis);
        }
        Tooltip.update(entry.getDisplayName(), entry.getStats(), timeLeft);
    }

    private double getTargetProgress() {
        if (entry == null || expireTime == 0 || entry.getDuration() <= 0) return 1;

        double left = expireTime - System.currentTimeMillis();
        return Math.min(Math.max(left / entry.getDuration(), 0), 1);
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        progress = MathUtil.lerp(progress, getTargetProgress(), 0.45 * partialTicks);
        setOutlineColor(Palette.RED.lerpHSB(Palette.GREEN, progress).setAlpha(1));
        clockSweep.setProgress(progress);
        super.render(partialTicks, mouseX, mouseY);
    }

}
