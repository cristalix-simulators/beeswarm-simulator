package dev.matswuuu.beeswarm.mod.utils.text;

import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import gg.cristalix.enginex.util.function.TextFormatter;
import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.event.tick.PreRenderEvent;

import java.text.DecimalFormat;
import java.util.regex.Pattern;

@UtilityClass
public class NumberTextFormatter {

    private static final String REGEX = "num\\((.*?)\\)";
    private static final Pattern PATTERN = Pattern.compile(REGEX);

    public boolean keyDown;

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
        return numberFormatter(text, new DecimalFormat("#,###"));
    }

    public Text newText(String text) {
        val textElement = new Text(text);
        textElement.addFormatter(NumberTextFormatter.numberFormatter(textElement));
        return textElement;
    }

    public Text newText() {
        return newText("");
    }

}
