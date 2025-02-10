package dev.matswuuu.beeswarm.mod.element.progressbar;

import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import dev.matswuuu.beeswarm.util.TimeUtil;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MathUtil;
import ru.cristalix.enginex.util.math.V3;

import java.time.Instant;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class NumericProgressBar extends HorizontalLayout {
    
    final CarvedRectangle bar = new CarvedRectangle();
    final NumericText textElement = new NumericText();

    double progress;
    double needProgress;
    double changeSpeed = 0.45;
    long startTime;
    long endTime;
    boolean timer;

    boolean autoTextOnTimer = false;

    public NumericProgressBar() {
        this(0);
    }

    public NumericProgressBar(double progress) {
        this(progress, 0);
    }

    public NumericProgressBar(double progress, double inset) {
        this(progress, inset, Palette.BLUE);
    }

    public NumericProgressBar(double progress, double inset, Color color) {
        setInset(new V3(inset, 0));

        bar.setOriginAndAlign(Relative.LEFT)
                .setColor(color)
                .setHideFromHierarchy(true);
        textElement.setOriginAndAlign(Relative.CENTER)
                .setHideFromHierarchy(true);

        setColor(new Color(0, 0, 0, 0.62));
        addChild(bar, textElement);
        setProgressInstant(progress);
    }

    @Override
    public void rescale() {
        // yes that's possible... Falmer moment
        if (bar == null || textElement == null) return;

        bar.setSizeX((size.getX() - inset.getX() * 2) * progress)
                .setSizeY(size.getY() - inset.getY() * 2)
                .setPos(new V3(inset.getX(), 0, bar.getPos().getZ()));
    }

    public String getText() {
        return textElement.getValue();
    }

    public NumericProgressBar setText(String text) {
        this.textElement.setValue(text);
        return this;
    }

    public double getRenderProgress() {
        return progress;
    }

    public double getProgress() {
        return needProgress;
    }

    public NumericProgressBar setProgress(double progress) {
        this.needProgress = Math.min(Math.max(progress, 0), 1);
        return this;
    }

    public NumericProgressBar setChangeSpeed(double changeSpeed) {
        this.changeSpeed = changeSpeed;
        return this;
    }

    public NumericProgressBar setAutoTextOnTimer(boolean autoTextOnTimer) {
        this.autoTextOnTimer = autoTextOnTimer;
        return this;
    }

    public void stopTimer() {
        startTime = 0;
        endTime = 0;
        timer = false;
    }

    public void setTimer(long time) {
        val startTime = TimeUtil.millis();
        setTimer(startTime, startTime + time);
    }

    public void setTimer(long startTime, long endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
        timer = true;
    }

    public long getTimerStart() {
        return startTime;
    }

    public long getTimerEnd() {
        return endTime;
    }

    public NumericProgressBar setProgressInstant(double progress) {
        internalSetProgress(progress);
        this.needProgress = this.progress;
        return this;
    }

    private void internalSetProgress(double progress) {
        this.progress = Math.min(Math.max(progress, 0), 1);
        rescale();
    }

    @Override
    public NumericProgressBar setCarveSize(double carveSize) {
        super.setCarveSize(carveSize);
        bar.setCarveSize(carveSize);
        return this;
    }

    @Override
    public void preRender(double partialTicks, double mouseX, double mouseY) {
        super.preRender(partialTicks, mouseX, mouseY);

        val currentMillis = Instant.now().toEpochMilli();
        if (currentMillis < endTime) {
            val dif1 = (double) endTime - startTime;
            var dif2 = (double) endTime - currentMillis;
            if (dif2 <= 50) dif2 = 0;
            setProgress(dif2 / dif1);
            val seconds = (int) (dif2 / 1000);
            if (autoTextOnTimer)
                textElement.setValue(Enginex.formatSeconds(seconds));
        } else if (timer) {
            timer = false;
            setProgressInstant(0);
        }

        val newProgress = MathUtil.lerp(progress, needProgress, changeSpeed * Enginex.getPartialTicks());
        if (newProgress != progress) internalSetProgress(newProgress);
    }

}
