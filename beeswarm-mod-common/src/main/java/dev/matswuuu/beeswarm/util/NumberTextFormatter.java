package dev.matswuuu.beeswarm.util;

import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.util.function.TextFormatter;
import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import org.lwjgl.input.Keyboard;

import java.text.DecimalFormat;
import java.util.regex.Pattern;

@UtilityClass
public class NumberTextFormatter {

    private static final String REGEX = "num\\((.*?)\\)";
    private static final Pattern PATTERN = Pattern.compile(REGEX);
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,###.##");

    public boolean keyDown;

    static {
        Enginex.registerEvent(GameTickPre.class, event -> {
            val showFull = BeanInjector.getInstance().get(SettingsService.class)
                    .getBoolean(Settings.SHOW_FULL_NUMBERS);
            if (showFull) {
                keyDown = true;
            } else {
                keyDown = Keyboard.isKeyDown(Bind.FULL_NUMBER_BIND.getKeyCode());
            }
        });
    }

    public TextFormatter numberFormatter(Text text, DecimalFormat decimalFormat) {
        text.registerEvent(PreRenderEvent.class, event ->
                text.setValue(text.getOriginalText())
        );
        return word -> {
            val matcher = PATTERN.matcher(word);
            val result = new StringBuilder();
            var lastEnd = 0;

            while (matcher.find()) {
                result.append(word, lastEnd, matcher.start());

                val stringNumber = matcher.group(1);
                try {
                    val number = Double.parseDouble(stringNumber);
                    result.append(keyDown ?
                            decimalFormat.format(number) :
                            NumberFormatter.formatNumber(number));
                } catch (NumberFormatException ignore) {
                    result.append(stringNumber);
                }

                lastEnd = matcher.end();
            }

            return result.append(word.substring(lastEnd)).toString();
        };
    }

    public TextFormatter numberFormatter(Text text) {
        return numberFormatter(text, DECIMAL_FORMAT);
    }

    public Text newText(String text, DecimalFormat decimalFormat) {
        val textElement = new Text(text);
        textElement.addFormatter(NumberTextFormatter.numberFormatter(textElement, decimalFormat));
        return textElement;
    }

    public Text newText(String text) {
        return newText(text, DECIMAL_FORMAT);
    }

    public Text newText() {
        return newText("");
    }

    public void addFormatter(Text text) {
        text.addFormatter(NumberTextFormatter.numberFormatter(text));
    }

}
