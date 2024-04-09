package org.matswuuu.entity.mob.enemy.antchallenge;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TextInfo extends VerticalLayout {
    Text text = (Text) new Text()
            .setLineHeight(24.0)
            .setOrigin(Relative.CENTER)
            .setAlign(new V3(0.5, 0.5, 0.5))
            .setPos(new V3(0.0, 0.0, -0.05));

    ProgressBar progressBar = (ProgressBar) new ProgressBar()
            .setColor(Palette.GREEN_LIGHT)
            .setSize(new V3(200, 30))
            .setAlign(new V3(0.5, 0.5, 0.5))
            .setPos(new V3(0.0, 0.0, -0.05))
            .setOriginAndAlign(Relative.BOTTOM);
    
    public TextInfo() {
        setPos(new V3(-47, 106, 31));
        setInset(new V3(14.0, 14.0));
        setOrigin(new V3(0.5, 0.5, 0.5));
        setRotation(new V3(0, 180));
        setScale(new V3(0.15, 0.15, 0.15).multiply(5));
        setOutline(16.65);
        setSpacing(10);
        setColor(Palette.BLACK.alpha(0.62));
        addChild(text, progressBar);
        setRenderSize(new V3(super.size.getX(), super.size.getY(), super.size.getX()));

        progressBar.getBar()
                .setPos(new V3(0.0, 0.0, -0.05))
                .setColor(Palette.RED_LIGHT);
        progressBar.getText()
                .setAlign(new V3(0.5, 0.5, 0.5))
                .setPos(new V3(0.0, 0.0, -0.05));

        onPreTransform((element) -> {
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            val rotation = getRotation()
                    .setX(-renderViewEntity.getPrevRotationPitch())
                    .setY(renderViewEntity.getPrevRotationYaw());

            if (Enginex.getGameSettings().getThirdPersonView() == 2)
                rotation.add(0.0, 180.0, 0.0).multiply(new V3(-1.0, 1.0, 1.0));
        });
    }

    public void update(int minutes, int seconds, int round, int score, long collected, long required) {
        var time = minutes + ":" + seconds;
        if (seconds < 10) time = minutes + ":0" + seconds;

        val template = "Время: §c%s \n§rРаунд: §c%s \n§rСчет: §c%s";
        text.setValue(String.format(template, time, round, score));

        progressBar.setProgress((double) collected / required)
                .setText(Utils.format(collected) + "/" + Utils.format(required));

        rescale();
        setRenderSize(new V3(super.size.getX(), super.size.getY(), super.size.getX()));
    }
}
