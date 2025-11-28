package dev.matswuuu.beeswarm.element;

import dev.matswuuu.beeswarm.element.event.DurationUpdateEvent;
import dev.matswuuu.beeswarm.util.TimeFormatter;
import gg.cristalix.enginex.Texture;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.lwjgl.input.Keyboard;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DurationElement extends HorizontalLayout {

    final Map<TimeUnit, Integer> timeUnits = new EnumMap<>(TimeUnit.class);
    final Map<TimeUnit, Text> timeTexts = new EnumMap<>(TimeUnit.class);

    long minTime;
    long maxTime;

    public DurationElement() {
        setSpacing(8);
    }

    private static int getMax(TimeUnit timeUnit) {
        switch (timeUnit) {
            case SECONDS:
            case MINUTES:
                return 60 - 1;
            case HOURS:
                return 24 - 1;
            case DAYS:
                return 365 - 1;
            default:
                return 1;
        }
    }

    private long clampMillis(long millis) {
        if (maxTime > 0) millis = Math.min(millis, maxTime);
        if (minTime > 0) millis = Math.max(millis, minTime);
        return millis;
    }

    private void setValue(TimeUnit timeUnit, int value, Text text) {
        if (text == null) return;
        timeUnits.put(timeUnit, value);
        text.setValue(I18n.of(TimeFormatter.getKey(timeUnit), String.format("§a%s§r", value)));
    }

    private void update(TimeUnit timeUnit, int multiplier, Text text) {
        var v = 1;
        if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) v = 10;
        else if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) v = 5;

        var value = timeUnits.getOrDefault(timeUnit, 0);
        value = Math.max(0, Math.min(getMax(timeUnit), value + v * multiplier));

        timeUnits.put(timeUnit, value);
        val millis = getMillis();
        val clamped = clampMillis(millis);

        if (clamped != millis) {
            timeUnits.put(timeUnit, timeUnits.getOrDefault(timeUnit, 0) - v * multiplier);
            return;
        }

        setValue(timeUnit, value, text);
        fireEvent(new DurationUpdateEvent(this));
    }

    public DurationElement setMinTime(long minTime, TimeUnit unit) {
        this.minTime = unit.toMillis(minTime);
        if (maxTime > 0 && this.minTime > maxTime) {
            this.minTime = maxTime;
        }
        return this;
    }

    public DurationElement setMaxTime(long maxTime, TimeUnit unit) {
        this.maxTime = unit.toMillis(maxTime);
        if (minTime > 0 && this.maxTime < minTime) {
            this.maxTime = minTime;
        }
        return this;
    }

    public DurationElement add(TimeUnit timeUnit) {
        val plusImage = new Image(Texture.DROP_DOWN_ARROW.getPath())
                .setSize(new V3(16, 16))
                .setRotation(new V3(0, 0, 180))
                .setOrigin(Relative.CENTER);
        val plusImageWrapper = new VerticalLayout()
                .addChild(plusImage);
        val minusImage = new Image(Texture.DROP_DOWN_ARROW.getPath())
                .setSize(new V3(16, 16))
                .setOrigin(Relative.CENTER);
        val minusImageWrapper = new VerticalLayout()
                .addChild(minusImage);

        val textLayout = new VerticalLayout()
                .addChild(plusImageWrapper, minusImageWrapper);

        val timeText = new Text()
                .setOriginAndAlign(Relative.CENTER);
        timeTexts.put(timeUnit, timeText);

        plusImageWrapper.registerEvent(MouseLeftReleaseEvent.class, event ->
                update(timeUnit, 1, timeText));
        minusImageWrapper.registerEvent(MouseLeftReleaseEvent.class, event ->
                update(timeUnit, -1, timeText));

        update(timeUnit, 0, timeText);

        val layout = new HorizontalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(timeText, textLayout);
        addChild(layout);
        return this;
    }

    public long getMillis() {
        return timeUnits.entrySet().stream()
                .mapToLong(e -> e.getKey().toMillis(e.getValue()))
                .sum();
    }

    public void setTime(long value, TimeUnit unit) {
        var millis = unit.toMillis(value);
        millis = clampMillis(millis);

        val days = TimeUnit.MILLISECONDS.toDays(millis);
        millis -= TimeUnit.DAYS.toMillis(days);

        val hours = TimeUnit.MILLISECONDS.toHours(millis);
        millis -= TimeUnit.HOURS.toMillis(hours);

        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        millis -= TimeUnit.MINUTES.toMillis(minutes);

        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis);

        setValue(TimeUnit.DAYS, (int) days, timeTexts.get(TimeUnit.DAYS));
        setValue(TimeUnit.HOURS, (int) hours, timeTexts.get(TimeUnit.HOURS));
        setValue(TimeUnit.MINUTES, (int) minutes, timeTexts.get(TimeUnit.MINUTES));
        setValue(TimeUnit.SECONDS, (int) seconds, timeTexts.get(TimeUnit.SECONDS));
    }

}
