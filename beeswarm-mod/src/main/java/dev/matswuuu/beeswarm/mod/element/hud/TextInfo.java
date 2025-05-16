package dev.matswuuu.beeswarm.mod.element.hud;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.component.SocialsUpdateStateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TextInfo extends CarvedRectangle {

    Map<String, Text> texts = new HashMap<>();

    Text titleText;
    VerticalLayout textLayout;

    public TextInfo() {
        titleText = new Text()
                .setAutoSkip(200)
                .setOriginAndAlign(Relative.CENTER);
        textLayout = new VerticalLayout(8)
                .setOriginAndAlign(Relative.TOP_LEFT);

        val mainLayout = new VerticalLayout(14){
            @Override
            public void rescale() {
                super.rescale();
                TextInfo.super.setSize(size.add(28, 28, 0));
            }
        };

        mainLayout.setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, textLayout);
        setPos(new V3(-16, 0));
        setColor(Palette.BLACK_62);
        setOriginAndAlign(Relative.RIGHT);
        addChild(mainLayout);

        registerEvent(SocialsUpdateStateEvent.class, event -> {
            val menuOpened = event.isMenuOpened();
            setPos(menuOpened ? new V3(-80, 0) : new V3(-16, 0));
        });
    }

    public TextInfo setAutoSkip(double autoSkip) {
        titleText.setAutoSkip(autoSkip);
        return this;
    }

    public TextInfo setTitle(String title) {
        titleText.setValue(title);
        return this;
    }

    public TextInfo addText(String value) {
        val text = new Text(value);
        texts.put(value, text);
        textLayout.addChild(text);
        return this;
    }

    public TextInfo addText(String key, Object... args) {
        addText(key);
        updateText(key, args);
        return this;
    }

    public void updateText(String key, Object... args) {
        texts.get(key).setValue(I18n.of(key, args));
    }

}
