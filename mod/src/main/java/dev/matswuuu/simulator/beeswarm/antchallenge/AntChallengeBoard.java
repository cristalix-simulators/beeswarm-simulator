package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.util.TimeUtils;
import dev.matswuuu.simulator.util.VisualUtils;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.concurrent.TimeUnit;

/**
 * The board of the ant challenge, floating over the challenge's field and facing the camera: a
 * title, the round, the points scored and the time left, and a bar of the pollen collected towards
 * what the round asks for. Fed by {@link UpdateAntChallengeDataPayload}; the time left is counted
 * down here, between the server's updates.
 */
public class AntChallengeBoard extends VerticalLayout {

    private static final double WIDTH = 200;
    private static final double ROW_HEIGHT = 12;
    private static final double SCALE = 0.4;
    /**
     * How far from the board, in blocks, it is still drawn. The field is large, and the board floats
     * over its middle.
     */
    private static final double RENDER_DISTANCE = 64;
    /**
     * How far in front of the backgrounds the texts are drawn, so they do not z-fight.
     */
    private static final double TEXT_Z = -0.02;
    private static final String TITLE = "§cМуравьиное испытание";

    private final Text roundText = valueText();
    private final Text pointsText = valueText();
    private final Text timeText = valueText();
    private final Text pollenText;
    private final ProgressBar pollenBar;

    /**
     * The client's epoch millis the try ends at.
     */
    private long endsAt;
    /**
     * The whole seconds left the time text shows, so it is only set again when they change.
     */
    private long shownSecondsLeft = -1;

    public AntChallengeBoard() {
        Text titleText = new Text(TITLE)
                .setFont(Font.MINECRAFT_FIVE)
                .setShadow(true)
                .setClientAutoSkip(WIDTH)
                .setPosZ(TEXT_Z)
                .setOriginAndAlign(Relative.CENTER);
        Container titleContainer = new Container()
                .setSize(new V3(WIDTH, 16))
                .addChild(titleText);

        this.pollenText = new Text()
                .setShadow(true)
                .setPosZ(-0.05)
                .setOriginAndAlign(Relative.CENTER);
        this.pollenBar = new ProgressBar()
                .setCarveSize(2)
                .setColor(Palette.BLACK_28)
                .setSize(new V3(WIDTH, 18))
                .addChild(pollenText);
        pollenBar.getBar()
                .setColor(Palette.GREEN)
                .setPosZ(-0.01);

        setInset(12);
        setSpacing(8);
        setOutline(16.65);
        setColor(Palette.WORLD_GRAY);
        setScale(SCALE);
        setOrigin(0.5, 0.5, 0.5);
        setWorldRenderDistance(RENDER_DISTANCE);
        addChild(
                titleContainer,
                row("Раунд", roundText),
                row("Очки", pointsText),
                row("Осталось", timeText),
                new Text("§7Пыльца").setShadow(true).setPosZ(TEXT_Z).setOriginAndAlign(Relative.LEFT),
                pollenBar
        );
        setEnabled(false);

        VisualUtils.registerRotation(this);
        registerEvent(PreTickEvent.class, event -> updateTimeLeft());
        registerEvent(PreTransformEvent.class, event -> {
            V3 size = getSize();
            double side = Math.max(size.getX(), size.getY());
            setRenderSize(new V3(side, side, side));
        });
    }

    public void apply(UpdateAntChallengeDataPayload payload) {
        if (!payload.isActive()) {
            setEnabled(false);
            return;
        }

        setPos(MessageUtils.from(payload.getPos()));

        long clockOffset = payload.getServerTime() - System.currentTimeMillis();
        this.endsAt = payload.getEndsAt() - clockOffset;
        this.shownSecondsLeft = -1;

        roundText.setValue("§e" + payload.getRound());
        pointsText.setValue("§a" + payload.getPoints());

        BigNumber collected = payload.getCollected() == null ? BigNumber.ZERO : payload.getCollected();
        BigNumber required = payload.getRequired() == null ? BigNumber.ZERO : payload.getRequired();
        double progress = required.greaterThan(0) ? Math.min(collected.divide(required).toDouble(), 1) : 1;
        pollenBar.setProgress(progress);
        pollenText.setValue(collected.getFormatted() + " / " + required.getFormatted());

        updateTimeLeft();
        setEnabled(true);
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
        return new Text()
                .setShadow(true)
                .setPosZ(TEXT_Z)
                .setOriginAndAlign(Relative.RIGHT);
    }

    private static Container row(String label, Text valueText) {
        Text labelText = new Text("§f" + label)
                .setShadow(true)
                .setPosZ(TEXT_Z)
                .setOriginAndAlign(Relative.LEFT);
        return new Container()
                .setSize(new V3(WIDTH, ROW_HEIGHT))
                .addChild(labelText, valueText);
    }

}
