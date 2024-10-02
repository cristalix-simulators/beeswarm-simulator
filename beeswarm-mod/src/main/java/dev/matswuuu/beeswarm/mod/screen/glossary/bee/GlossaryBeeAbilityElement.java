package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.FocusedEvent;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.json.JsonContext;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.sound.Sound;
import ru.cristalix.enginex.util.sound.SoundPlayer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class GlossaryBeeAbilityElement extends Mask {

    public static final String COMPONENT_ID = "glossary-bee-ability-element";

    Image arrow;
    Mask informationMask;

    double expandedSizeY;
    boolean expanded;

    public GlossaryBeeAbilityElement() {
        setOrigin(Relative.TOP);
        setAlign(Relative.CENTER);
    }

    private void expand() {
        Animation.play(arrow, "rotate", 0.15, (e, progress) ->
                arrow.setRotationZ(180 * progress)
        );

        informationMask.setEnabled(true);

        Animation.play(informationMask, "play", 0.15, (e, progress) -> {
            val y = expandedSizeY * progress;
            setSizeY(32 + y);
            informationMask.setSizeY(y);
        });
    }

    private void collapse() {
        Animation.play(arrow, "rotate", 0.15, (e, progress) ->
                arrow.setRotationZ(180 - 180 * progress)
        );

        Animation.play(informationMask, "play", 0.15, (e, progress) -> {
            val y = expandedSizeY * (1 - progress);
            setSizeY(32 + y);
            informationMask.setSizeY(y);
        }).onComplete(e -> {
            informationMask.setEnabled(false);
            setInteractive(true);
        });
    }

    private void changeState(boolean expanded) {
        if (Animation.hasAnimation(informationMask, "play")) return;
        this.expanded = expanded;

        if (expanded) {
            expand();
            SoundPlayer.play(Sound.RANDOM_CLICK, 1, 1.3f);
        } else collapse();
    }

    private void setupNameCarved() {
        val nameCarved = getElementById("name-carved", CarvedRectangle.class);
        val baseColor = nameCarved.getColor();
        val hoverColor = Palette.getHoverColor(baseColor);
        nameCarved.registerEvent(HoverEvent.class, event ->
                nameCarved.smoothChangeColor(event.isHover() ? hoverColor : baseColor, 0.15)
        );

        nameCarved.registerEvent(FocusedEvent.class,
                event -> changeState(event.isFocused()));
        nameCarved.registerEvent(MouseLeftReleaseEvent.class,
                event -> changeState(!expanded));
    }

    private void setupInformationCarved() {
        informationMask = getElementById("information-mask");
    }

    // not done yet
    public void setGifted(boolean gifted) {

    }

    @Override
    public void fromJson(JsonContext context) {
        super.fromJson(context);
        setupNameCarved();
        setupInformationCarved();
        arrow = getElementById("arrow");
        expandedSizeY = informationMask.getSize().getY();
        collapse();
    }

    @Override
    public Mask clone() {
        return copy(new GlossaryBeeAbilityElement());
    }

}
