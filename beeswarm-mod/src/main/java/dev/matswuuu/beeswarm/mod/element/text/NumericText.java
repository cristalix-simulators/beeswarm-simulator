package dev.matswuuu.beeswarm.mod.element.text;

import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.service.logger.LoggingService;
import dev.xdark.clientapi.render.FontRenderer;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NumericText extends Text {

    private static final String REGEX = "num\\((.*?)\\)";
    private static final Pattern _PATTERN = Pattern.compile(REGEX);

    public static boolean keyDown;

    @Setter
    DecimalFormat decimalFormat = new DecimalFormat("#,###");

    boolean lastState;

    public NumericText() {
        this(" ");
    }

    public NumericText(String text) {
        this(text == null ? new String[]{"null"} : text.split("\n"));
    }

    public NumericText(Collection<String> lines) {
        this(lines == null ? new String[]{"null"} : lines.toArray(new String[0]));
    }

    public NumericText(String... lines) {
        setValue(lines);
        setColor(new Color(1d, 1d, 1d, 1d));
        registerEvent(PreTickEvent.class, event -> {
            val lang = Enginex.getClientApi().languageManager().getCurrentLanguage().getCode();
            if (!lang.equals(lastLang) || keyDown != lastState) {
                setLines(originalLines);
            }
        });
    }

    public String extractNumbers(String line) {
        val matcher = _PATTERN.matcher(line);
        val result = new StringBuilder();
        var lastEnd = 0;

        while (matcher.find()) {
            result.append(line, lastEnd, matcher.start());

            val stringNumber = matcher.group(1);
            try {
                val number = Double.parseDouble(stringNumber);
                result.append(keyDown ?
                        decimalFormat.format(number) :
                        NumberFormatter.formatNumber(number));
            } catch (NumberFormatException ignore) {
                LoggingService.error("NumericText: Could not format number '%s'", stringNumber);
            }

            lastEnd = matcher.end();
        }

        return result.append(line.substring(lastEnd)).toString();
    }

    @Override
    protected Text setLines(String... newLines) {
        val locale = Enginex.getClientApi().languageManager().getCurrentLocale();
        this.lines = Arrays.stream(newLines)
                .map(line -> extractNumbers(locale.formatMessage(line)))
                .flatMap(line -> Arrays.stream(line.split("\\\\n|\n")))
                .toArray(String[]::new);

        if (autoSkip != -1) autoSkipLines();

        lineWidthCache = new double[lines.length];
        val fontRenderer = Enginex.getClientApi().fontRenderer();
        for (var i = 0; i < lines.length; i++) {
            lineWidthCache[i] = fontRenderer.getStringWidth(lines[i]);
        }

        val maxWidth = Arrays.stream(lineWidthCache).max().orElse(0);
        val height = (lines.length - 1) * lineHeight + 16;

        setSize(new V3(maxWidth * 2, height, 0));

        lastLang = Enginex.getClientApi().languageManager().getCurrentLanguage().getCode();
        lastState = keyDown;
        markDirty();

        return this;
    }

}
