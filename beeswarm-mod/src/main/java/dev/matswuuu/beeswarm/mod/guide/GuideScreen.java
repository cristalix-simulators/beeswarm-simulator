package dev.matswuuu.beeswarm.mod.guide;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.List;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuideScreen extends GuiScreen {

    private static final String SELECTED_IMAGE = "";
    private static final String UNSELECTED_IMAGE = "";
    private static final ButtonColor TRANSPARENT = ButtonColor.createColor(
            "TRANSPARENT", Palette.WHITE_0, Palette.WHITE_0, Palette.WHITE_0, Palette.WHITE_0);

    List<String> keys;

    Image image;
    Text text;

    @NonFinal
    int index;

    public GuideScreen(List<String> keys) {
        this.keys = keys;

        val lastButton = new Button()
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.LEFT);
        lastButton.registerEvent(ButtonLeftActionEvent.class, event -> select(index - 1));
        val nextButton = new Button()
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.RIGHT);
        nextButton.registerEvent(ButtonLeftActionEvent.class, event -> select(index + 1));
        image = new Image()
                .setSize(new V3(580, 326))
                .setOutlineColor(Palette.WHITE_28)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(lastButton, nextButton);

        val imagesLayout = new HorizontalLayout()
                .setSpacing(8)
                .setEnabled(keys.size() > 1);
        for (var i = 0; i < keys.size(); i++) {
            val button = new Button(TRANSPARENT)
                    .setId(i + "-image");
            imagesLayout.addChild(button);
        }

        text = new Text()
                .setAutoSkip(500);

        val layout = new VerticalLayout()
                .setSpacing(14)
                .addChild(image, imagesLayout, text);

        addChild(layout);
    }

    private void select(int index) {
        getElementById(this.index + "-image", AbstractButton.class).setText(UNSELECTED_IMAGE);

        val last = keys.size() - 1;
        if (index < 0) this.index = last;
        else if (index > last) this.index = 0;
        else this.index = index;

        getElementById(this.index + "-image", AbstractButton.class).setText(SELECTED_IMAGE);
        val key = keys.get(this.index);
        image.setTexture(key);
        text.setValue(String.format(I18NPattern.GUIDE_SCREEN_TEXT_PATTERN, key));
    }

}
