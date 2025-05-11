package dev.matswuuu.beeswarm.mod.element.entity.enemy.ant;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.beeswarm.util.TimeUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.component.SocialsUpdateStateEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntChallengeTextInfo extends CarvedRectangle {

    Text roundText = new Text();
    Text scoreText = new Text();
    Text timeText = new Text();
    ProgressBar progressBar;

    @NonFinal
    long endTime;
    @NonFinal
    long collected;
    @NonFinal
    long required;

    public AntChallengeTextInfo() {
        val challengeNameText = new Text(I18N.BEESWARM_STRUCTURE_ANT_ACCESSOR_LOCALIZED_NAME)
                .setAutoSkip(300)
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP);

        val informationLayout = new VerticalLayout(8)
                .setPos(new V3(14, challengeNameText.getSize().getY() + 28))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(roundText, scoreText, timeText);

        progressBar = new ProgressBar()
                .setCarveSize(2)
                .setColor(Palette.GREY_MIDDLE.alpha(0.62))
                .setPos(new V3(0, -32))
                .setOriginAndAlign(Relative.BOTTOM);
        progressBar.getBar()
                .setSizeY(8)
                .setColor(Palette.GREEN);
        progressBar.getTextElement()
                .setPos(new V3(0, 18));

        val challengeNameTextSize = challengeNameText.getSize();
        progressBar.setSize(new V3(challengeNameTextSize.getX(), 6));

        val x = challengeNameTextSize.getX() + 28;
        val y = 14 + challengeNameTextSize.getY() + 14 +
                informationLayout.getSize().getY() + 14 +
                progressBar.getSize().getY() + 18 + 14;

        setSize(new V3(x, y));
        setColor(Palette.BLACK_62);
        setPos(new V3(-16, 0));
        setOriginAndAlign(Relative.RIGHT);
        addChild(challengeNameText, informationLayout, progressBar);

        registerEvent(SocialsUpdateStateEvent.class, event -> {
            val menuOpened = event.isMenuOpened();
            setPos(menuOpened ? new V3(-80, 0) : new V3(-16, 0));
        });
    }

    private void updateProgressBar(double progress) {
        progressBar.setProgress(progress)
                .setText(NumberFormatter.formatNumber(collected) + "/" + NumberFormatter.formatNumber(required));
    }

    private void updateTimeLeft() {
        val timeLeft = (endTime - TimeUtil.millis()) / 1_000;
        val minutes = timeLeft / 60;
        val seconds = timeLeft % 60;
        timeText.setValue(I18n.of(I18N.BEESWARM_CHALLENGE_ANT_ANT_TIME_LEFT,
                String.format("%02d:%02d", minutes, seconds)));
    }

    public void start(long duration) {
        roundText.setValue(I18n.of(I18N.BEESWARM_CHALLENGE_ANT_ANT_CURRENT_ROUND, 1));
        scoreText.setValue(I18n.of(I18N.BEESWARM_CHALLENGE_ANT_ANT_CURRENT_SCORE, 0));
        updateProgressBar(0);

        endTime = TimeUtil.millis() + duration;
        updateTimeLeft();
        Overlay.add(this);
    }

    public void update(int score, long collected) {
        this.collected = collected;

        scoreText.setValue(I18n.of(I18N.BEESWARM_CHALLENGE_ANT_ANT_CURRENT_SCORE, score));
        updateTimeLeft();
        updateProgressBar((double) collected / required);
    }

    public void startNewRound(int round, long required) {
        this.required = required;

        roundText.setValue(I18n.of(I18N.BEESWARM_CHALLENGE_ANT_ANT_CURRENT_ROUND, round));
        updateProgressBar(0);
    }

}
