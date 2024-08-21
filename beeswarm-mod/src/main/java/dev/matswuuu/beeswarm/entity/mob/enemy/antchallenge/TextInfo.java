package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TextInfo extends CarvedRectangle {

    Text roundText = new Text();
    Text scoreText = new Text();
    Text timeText = new Text();
    ProgressBar progressBar;

    @NonFinal
    long collected;
    @NonFinal
    long required;
    
    public TextInfo() {
        val challengeNameText = new Text("Муравьиное испытание") // todo: move to localization
                .setScale(1.16)
                .setAutoSkip(150)
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP);

        // какое-то эмодзи раунд 1
        // мечи счёт 1
        // часы время 5:00
        val informationLayout = new VerticalLayout(8)
                .setPos(new V3(14, challengeNameText.getSize().getY() + 28))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(roundText, scoreText, timeText);

        progressBar = new ProgressBar()
                .setColor(Palette.GREEN_LIGHT)
                .setSize(new V3(200, 30))
                .setPos(new V3(0, -28))
                .setOriginAndAlign(Relative.BOTTOM);

        setColor(Palette.GREY_DARK.alpha(0.62));
        setPos(new V3(-14, 0));
        setOriginAndAlign(Relative.RIGHT);
        addChild(challengeNameText, informationLayout);
    }

    private void updateProgressBarText() {
        progressBar.setText(
                Utils.formatNumber(collected) + "/" + Utils.formatNumber(required));
    }

    public void updateNewRound(int round, long required) {
        this.required = required;

        roundText.setValue(round);
        progressBar.setProgress(0);
        updateProgressBarText();
    }

    public void update(int score, long collected, long timeLeft) {
        this.collected = collected;

        scoreText.setValue(score);
        progressBar.setProgress((double) collected / required);
        updateProgressBarText();
    }

    public void update(int minutes, int seconds, int round, int score, long collected, long required) {
        text.setValue(I18n.of("beeswarm.antchallenge.time-template", minutes, seconds, round, score));
        progressBar.setProgress((double) collected / required)
                .setText(Utils.formatNumber(collected) + "/" + Utils.formatNumber(required));
    }

}
