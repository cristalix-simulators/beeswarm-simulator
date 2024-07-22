package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TextInfo extends VerticalLayout {

    Text text;
    ProgressBar progressBar;
    
    public TextInfo() {
        text = new Text()
                .setLineHeight(24)
                .setOrigin(Relative.CENTER)
                .setAlign(new V3(0.5, 0.5, 0.5))
                .setPos(new V3(0, 0, -0.5));
        progressBar = new ProgressBar()
                .setColor(Palette.GREEN_LIGHT)
                .setSize(new V3(200, 30))
                .setAlign(new V3(0.5, 0.5, 0.5))
                .setPos(new V3(0, 0, -0.5))
                .setOriginAndAlign(Relative.BOTTOM);

        setPos(new V3(-47, 106, 31));
        setInset(new V3(14, 14));
        setOrigin(new V3(0.5, 0.5, 0.5));
        setRotation(new V3(0, 180));
        setScale(new V3(0.15, 0.15, 0.15).multiply(5));
        setOutline(16.65);
        setSpacing(10);
        setColor(Palette.BLACK.alpha(0.62));
        addChild(text, progressBar);
        setRenderSize(new V3(super.size.getX(), super.size.getY(), super.size.getX()));

        progressBar.getBar()
                .setPos(new V3(0, 0, -0.5))
                .setColor(Palette.RED_LIGHT);
        progressBar.getText()
                .setAlign(new V3(0.5, 0.5, 0.5))
                .setPos(new V3(0, 0, -0.5));

        registerEvent(PreTransformEvent.class, event -> {
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            val rotation = getRotation()
                    .setX(-renderViewEntity.getPrevRotationPitch())
                    .setY(renderViewEntity.getPrevRotationYaw());

            if (Enginex.getGameSettings().getThirdPersonView() == 2)
                rotation.add(0, 180, 0).multiply(new V3(-1, 1, 1));
        });
    }

    public void update(int minutes, int seconds, int round, int score, long collected, long required) {
        text.setValue(I18n.of("beeswarm.antchallenge.time-template", minutes, seconds, round, score));
        progressBar.setProgress((double) collected / required)
                .setText(Utils.formatNumber(collected) + "/" + Utils.formatNumber(required));

        rescale();
        setRenderSize(super.size.clone());
    }

}
