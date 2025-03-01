package dev.matswuuu.beeswarm.mod.element.text;

import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.service.logger.LoggingService;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PreTickEvent;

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
        super(lines);

        registerEvent(PreTickEvent.class, event -> {
            if (keyDown != lastState)
                setLines(originalLines);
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
        List<String> linesList = new ArrayList<>();

        for (String line : newLines) {
            line = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(line);
            line = extractNumbers(line);
            if (convertAmpCodes) line = convertAmpCodes(line);
            linesList.addAll(Arrays.asList(line.split("\\\\n|\n")));
        }
        this.lines = linesList.toArray(new String[0]);

        if (autoSkip != -1) autoSkipLines();
        lineWidthCache = new double[lines.length];
        val fontRenderer = Enginex.getClientApi().fontRenderer();

        for (int i = 0; i < lines.length; i++)
            lineWidthCache[i] = fontRenderer.getStringWidth(lines[i]);

        setSizeX(Arrays.stream(lineWidthCache).max().getAsDouble() * 2);
        setSizeY((lines.length - 1) * lineHeight + 16);

        lastLang = Enginex.getClientApi().languageManager().getCurrentLanguage().getCode();
        lastState = keyDown;
        markDirty();
        return this;
    }

}
