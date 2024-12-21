package dev.matswuuu.beeswarm.mod.element.hud;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.CarvedRectangleBuilder;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TextInfo extends CarvedRectangleBuilder {

    Map<String, Text> texts = new HashMap<>();

    String title;
    Collection<String> information;
    VerticalLayout informationLayout;

    public TextInfo(TextInfoBuilder<?, ?> builder) {
        this.title = builder.title;
        this.information = builder.information;

        val titleText = new Text(title)
                .setAutoSkip(300)
                .setOriginAndAlign(Relative.TOP);

        informationLayout = new VerticalLayout(8)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(titleText);
        for (val string : information) {
            val text = new Text(string);
            texts.put(string, text);
            informationLayout.addChild(text);
        }

        val size = informationLayout.getSize();
        setSizeX(size.getX() + 28);
        setSizeY(size.getY() + 28);
        setColor(Palette.BLACK.alpha(0.62));
        setOriginAndAlign(Relative.RIGHT);
        addChild(informationLayout);
    }

    public void updateText(String key, Object... args) {
        texts.get(key).setValue(I18n.of(key, args));
        val size = informationLayout.getSize();
        setSizeX(size.getX() + 28);
        setSizeY(size.getY() + 28);
    }

}
