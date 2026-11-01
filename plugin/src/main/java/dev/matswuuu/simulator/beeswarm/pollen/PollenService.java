package dev.matswuuu.simulator.beeswarm.pollen;

import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeSwarmStats;
import dev.matswuuu.simulator.number.BigNumber;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.alert.data.CursorMessage;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class PollenService {

    private static final String POLLEN_RESOURCE = "pollen";
    private static final String HONEY_RESOURCE = "honey";
    private static final long MERGE_WINDOW = Duration.ofSeconds(3).toMillis();

    private final Map<UUID, VisualData> playerVisuals = new HashMap<>();

    private void showVisuals(BeeSwarmPlayer simulatorPlayer,
                             BigNumber pollen,
                             BigNumber honey) {
        VisualData visualData = playerVisuals.computeIfAbsent(simulatorPlayer.getId(), _ -> new VisualData());
        if (visualData.shouldMerge()) {
            visualData.merge(pollen, honey);
        } else if (!visualData.isEmpty()) {
            CursorMessage cursorMessage = CursorMessage.builder()
                    .messages(
                            "§6+ §r\uE32B §6%s".formatted(visualData.honey.getFormatted()),
                            "§6+ §r\uE3C7 §6%s".formatted(visualData.pollen.getFormatted())
                    )
                    .build();
            Wada.get().getAlertManager().sendCursorMessage(cursorMessage, simulatorPlayer.getPlayer());
        }
    }

    /**
     * Harvests a flower: rolls a critical hit, instantly converts part of the collected pollen
     * into honey and puts the rest into the player's bag.
     *
     * <pre>
     * free     = capacity - currentPollen
     * critical = random[0, 1) &lt;= criticalChance
     * pollen   = harvestValue * pollenStat * (critical ? criticalPower : 1)
     * honey    = pollen * instantConversion
     * added    = min(pollen - honey, free)
     * </pre>
     *
     * {@code added} is credited to the {@code pollen} resource and {@code honey} to the
     * {@code honey} resource. The bag never exceeds its capacity: overflow pollen is discarded.
     * If the bag is already full ({@code free <= 0}), nothing is collected, honey included.
     * Honey is not reduced when the bag only partially fits the remaining pollen.
     *
     * @param simulatorPlayer the harvesting player
     * @param flower          the harvested flower
     */
    public void addPollen(BeeSwarmPlayer simulatorPlayer, Flower flower) {
        BigNumber capacity = simulatorPlayer.getStatValue(BeeSwarmStats.CAPACITY);
        BigNumber freeSpace = capacity.subtract(simulatorPlayer.requireResource(POLLEN_RESOURCE).getValue());
        if (freeSpace.lessThanOrEqual(BigNumber.ZERO)) {
            return;
        }

        double criticalChance = simulatorPlayer.getStatValue(BeeSwarmStats.CRITICAL_CHANCE).toDouble();
        boolean critical = ThreadLocalRandom.current().nextDouble() <= criticalChance;

        BigNumber pollen = flower.getHarvestValue()
                .multiply(simulatorPlayer.getStatValue(BeeSwarmStats.POLLEN).add(1));
        if (critical) {
            pollen = pollen.multiply(simulatorPlayer.getStatValue(BeeSwarmStats.CRITICAL_POWER));
        }

        BigNumber honey = pollen.multiply(simulatorPlayer.getStatValue(BeeSwarmStats.INSTANT_CONVERSION));
        BigNumber finalPollen = pollen.subtract(honey).atMost(freeSpace);

        simulatorPlayer.addResource(POLLEN_RESOURCE, finalPollen);
        simulatorPlayer.addResource(HONEY_RESOURCE, honey);

        showVisuals(simulatorPlayer, finalPollen, honey);
    }

    private static class VisualData {

        private BigNumber pollen;
        private BigNumber honey;
        private long updateTime;

        public VisualData() {
            this.pollen = BigNumber.ZERO;
            this.honey = BigNumber.ZERO;
            this.updateTime = System.currentTimeMillis();
        }

        public boolean shouldMerge() {
            return System.currentTimeMillis() < updateTime + MERGE_WINDOW;
        }

        public boolean isEmpty() {
            return pollen.equals(BigNumber.ZERO) && honey.equals(BigNumber.ZERO);
        }

        public void merge(BigNumber pollen, BigNumber honey) {
            this.pollen = this.pollen.add(pollen);
            this.honey = this.honey.add(honey);
        }

    }

}
