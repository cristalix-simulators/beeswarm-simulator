package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.TimeUtils;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.concurrent.TimeUnit;

/**
 * The scoreboard of the ant challenge on the right side of the screen: a title, the round, the
 * points scored and the time left, and a bar of the pollen collected towards what the round asks
 * for. Fed by {@link UpdateAntChallengeDataPayload}; the time left is counted down here, between
 * the server's updates.
 */
public class AntChallengeScoreboard extends VerticalLayout {

    private static final double X = -16;
    private static final double WIDTH = 200;
    private static final double ROW_HEIGHT = 12;
    private static final String TITLE = "§cМуравьиное испытание";

    private final Text roundText = valueText();
    private final Text pointsText = valueText();
    private final Text timeText = valueText();
    private final ProgressBar pollenBar;

    /**
     * The client's epoch millis the try ends at.
     */
    private long endsAt;
    /**
     * The whole seconds left the time text shows, so it is only set again when they change.
     */
    private long shownSecondsLeft = -1;

    public AntChallengeScoreboard() {
        Text titleText = new Text(TITLE)
                .setFont(Font.MINECRAFT_FIVE)
                .setClientAutoSkip(WIDTH)
                .setOriginAndAlign(Relative.CENTER);
        Container titleContainer = new Container()
                .setSize(new V3(WIDTH, 16))
                .addChild(titleText);

        this.pollenBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(WIDTH, 14));
        pollenBar.getBar().setColor(AbstractMenu.SUCCESS);

        setPos(new V3(X, 0));
        setOriginAndAlign(Relative.RIGHT);
        setSkipRenderWhenPlayerListOpen(true);
        setSkipRenderWhenDebugInfoOpen(true);
        setInset(12);
        setSpacing(8);
        setCarveSize(2);
        setColor(AbstractMenu.SURFACE_DIM);
        addChild(
                titleContainer,
                row("Раунд", roundText),
                row("Очки", pointsText),
                row("Осталось", timeText),
                new Text("§7Пыльца").setOriginAndAlign(Relative.LEFT),
                pollenBar
        );
        setEnabled(false);
    }

    public void apply(UpdateAntChallengeDataPayload payload) {
        if (!payload.isActive()) {
            setEnabled(false);
            return;
        }

        long clockOffset = payload.getServerTime() - System.currentTimeMillis();
        this.endsAt = payload.getEndsAt() - clockOffset;
        this.shownSecondsLeft = -1;

        roundText.setValue("§e" + payload.getRound());
        pointsText.setValue("§a" + payload.getPoints());

        BigNumber collected = payload.getCollected() == null ? BigNumber.ZERO : payload.getCollected();
        BigNumber required = payload.getRequired() == null ? BigNumber.ZERO : payload.getRequired();
        double progress = required.greaterThan(0) ? Math.min(collected.divide(required).toDouble(), 1) : 1;
        pollenBar.setProgress(progress);
        pollenBar.setText(collected.getFormatted() + " / " + required.getFormatted());

        updateTimeLeft();
        setEnabled(true);
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        updateTimeLeft();
        super.render(partialTicks, mouseX, mouseY);
    }

    private void updateTimeLeft() {
        long millisLeft = Math.max(0, endsAt - System.currentTimeMillis());
        // Rounded up, so the clock reads 0:00 only once the time is really up.
        long secondsLeft = (millisLeft + 999) / 1000;
        if (secondsLeft == shownSecondsLeft) return;

        shownSecondsLeft = secondsLeft;
        String color = secondsLeft <= 10 ? "§c" : "§e";
        timeText.setValue(color + TimeUtils.formatClock(TimeUnit.SECONDS, secondsLeft));
    }

    private static Text valueText() {
        return new Text().setOriginAndAlign(Relative.RIGHT);
    }

    private static Container row(String label, Text valueText) {
        Text labelText = new Text("§f" + label)
                .setOriginAndAlign(Relative.LEFT);
        return new Container()
                .setSize(new V3(WIDTH, ROW_HEIGHT))
                .addChild(labelText, valueText);
    }

}
