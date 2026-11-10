package dev.matswuuu.simulator.beeswarm.pollen;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.GooFlowerState;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.config.GooConfig;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.requirement.config.CollectPollenRequirement;
import dev.matswuuu.simulator.beeswarm.requirement.config.MakeHoneyRequirement;
import dev.matswuuu.simulator.beeswarm.stat.BeeSwarmStats;
import dev.matswuuu.simulator.beeswarm.text.ScalingTextService;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;
import dev.matswuuu.simulator.util.CooldownUtils;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.alert.data.CursorMessage;
import lombok.SneakyThrows;
import org.bukkit.Location;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class PollenService {

    private static final String POLLEN_RESOURCE = "pollen";
    private static final String HONEY_RESOURCE = "honey";
    private static final long MERGE_WINDOW = 800;
    private static final long BAG_FULL_COOLDOWN_SECONDS = 3;
    /**
     * How high above the bottom of the flower block, in blocks, the collected pollen text appears.
     */
    private static final double POLLEN_TEXT_HEIGHT = 1;

    private final Cache<UUID, VisualData> playerVisuals = CacheBuilder.newBuilder()
            .expireAfterWrite(30, TimeUnit.SECONDS)
            .build();
    private final List<PollenCollectListener> listeners = new ArrayList<>();
    private final ConfigSupplier<GooConfig> gooConfig;
    private final RequirementService requirementService;
    private final ScalingTextService scalingTextService;

    public PollenService(ConfigSupplier<GooConfig> gooConfig,
                         RequirementService requirementService,
                         ScalingTextService scalingTextService) {
        this.gooConfig = gooConfig;
        this.requirementService = requirementService;
        this.scalingTextService = scalingTextService;
    }

    public void register(PollenCollectListener listener) {
        listeners.add(listener);
    }

    @SneakyThrows
    private void showVisuals(BeeSwarmPlayer simulatorPlayer,
                             BigNumber pollen,
                             BigNumber honey) {
        VisualData visualData = playerVisuals.get(simulatorPlayer.getId(), VisualData::new);
        if (visualData.shouldMerge()) {
            visualData.merge(pollen, honey);
        } else {
            playerVisuals.invalidate(simulatorPlayer.getId());

            List<String> messages = new ArrayList<>();
            if (visualData.pollen.greaterThanOrEqual(1)) {
                messages.add("§6+ §r\uE3C7 §6%s".formatted(visualData.pollen.getFormatted()));
            }
            if (visualData.honey.greaterThanOrEqual(1)) {
                messages.add("§6+ §r\uE32B §6%s".formatted(visualData.honey.getFormatted()));
            }

            if (!messages.isEmpty()) {
                CursorMessage cursorMessage = CursorMessage.builder()
                        .messages(messages.toArray(String[]::new))
                        .build();
                Wada.get().getAlertManager().sendCursorMessage(cursorMessage, simulatorPlayer.getPlayer());
            }
        }
    }

    /**
     * Harvests a flower: rolls a critical hit, instantly converts part of the collected pollen
     * into honey and puts the rest into the player's bag.
     *
     * <pre>
     * free     = capacity * (1 + capacityMultiplier) - currentPollen
     * critical = random[0, 1) &lt;= criticalChance
     * gathered = min(harvestValue, gatherAmount) * multiplier
     * pollen   = gathered * pollenStat * (critical ? criticalPower : 1)
     * goo      = gooed ? baseGooConversion + gooConversion : 0
     * honey    = min(pollen * (instantConversion + goo), pollen)
     * added    = min(pollen - honey, free)
     * </pre>
     *
     * A flower is gooed while it has a {@link GooFlowerState}.
     * {@code added} is credited to the {@code pollen} resource and {@code honey} to the
     * {@code honey} resource. The bag never exceeds its capacity: overflow pollen is discarded.
     * If the bag is already full ({@code free <= 0}), nothing is collected, honey included, and the
     * player is notified at most once per {@value #BAG_FULL_COOLDOWN_SECONDS} seconds.
     * Honey is not reduced when the bag only partially fits the remaining pollen.
     *
     * <p>{@code added + honey} is credited to {@link CollectPollenRequirement}, so pollen converted on
     * the spot counts as collected and discarded overflow does not, and {@code honey} to
     * {@link MakeHoneyRequirement}.
     *
     * @param simulatorPlayer the harvesting player
     * @param flower          the harvested flower
     * @param gatherAmount    the most pollen to take from the flower's harvest value, {@code null}
     *                        for no cap, as the player's tool harvests
     * @param multiplier      the share of the gathered pollen that is collected, {@code 1} for all of it
     */
    public void addPollen(BeeSwarmPlayer simulatorPlayer,
                          Flower flower,
                          BigNumber gatherAmount,
                          double multiplier) {
        BigNumber freeSpace = getFreeSpace(simulatorPlayer);
        if (freeSpace.lessThanOrEqual(BigNumber.ZERO)) {
            CooldownUtils.execute(simulatorPlayer.getId() + "-bag-full",
                    () -> NotificationService.fail(simulatorPlayer, "§cВаш рюкзак заполнен!"),
                    BAG_FULL_COOLDOWN_SECONDS, TimeUnit.SECONDS
            );
            return;
        }

        double criticalChance = simulatorPlayer.getStatValue(BeeSwarmStats.CRITICAL_CHANCE).toDouble();
        boolean critical = ThreadLocalRandom.current().nextDouble() <= criticalChance;

        BigNumber gathered = gatherAmount == null
                ? flower.getHarvestValue()
                : flower.getHarvestValue().atMost(gatherAmount);
        if (multiplier != 1) {
            gathered = gathered.multiply(multiplier);
        }
        BigNumber pollen = gathered.multiply(simulatorPlayer.getStatValue(BeeSwarmStats.POLLEN).add(1));
        if (critical) {
            pollen = pollen.multiply(simulatorPlayer.getStatValue(BeeSwarmStats.CRITICAL_POWER));
        }

        BigNumber honey = pollen.multiply(simulatorPlayer.getStatValue(BeeSwarmStats.INSTANT_CONVERSION));
        if (flower.hasState(GooFlowerState.class)) {
            BigNumber gooConversion = simulatorPlayer.getStatValue(BeeSwarmStats.GOO_CONVERSION, BigNumber.ZERO)
                    .add(gooConfig.get().getBaseGooConversion());
            honey = honey.add(pollen.multiply(gooConversion)).atMost(pollen);
        }
        BigNumber finalPollen = pollen.subtract(honey).atMost(freeSpace);

        simulatorPlayer.addResource(POLLEN_RESOURCE, finalPollen);
        simulatorPlayer.addResource(HONEY_RESOURCE, honey);

        showVisuals(simulatorPlayer, finalPollen, honey);
        showPollenText(simulatorPlayer, flower, finalPollen);
        creditRequirements(simulatorPlayer, flower, finalPollen, honey);

        for (PollenCollectListener listener : listeners) {
            listener.onCollect(simulatorPlayer, pollen, finalPollen, honey);
        }
    }

    /**
     * Shows the pollen put into the bag over the flower, unless it rounds down to nothing.
     */
    private void showPollenText(BeeSwarmPlayer simulatorPlayer, Flower flower, BigNumber pollen) {
        if (pollen.lessThan(1)) return;

        Location location = flower.getBlock().getLocation().add(0.5, POLLEN_TEXT_HEIGHT, 0.5);
        scalingTextService.show(simulatorPlayer, location, "§6+%s".formatted(pollen.getFormatted()));
    }

    private void creditRequirements(BeeSwarmPlayer simulatorPlayer,
                                    Flower flower,
                                    BigNumber finalPollen,
                                    BigNumber honey) {
        BigNumber collected = finalPollen.add(honey);
        if (collected.greaterThan(BigNumber.ZERO)) {
            requirementService.callListeners(
                    simulatorPlayer,
                    CollectPollenRequirement.class,
                    new RequirementListener.Context(Map.of(
                            CollectPollenRequirement.QUANTITY, collected,
                            CollectPollenRequirement.COLOR, flower.getColor(),
                            CollectPollenRequirement.FIELD_NAME, flower.getFieldName()
                    ))
            );
        }
        if (honey.greaterThan(BigNumber.ZERO)) {
            requirementService.callListeners(
                    simulatorPlayer,
                    MakeHoneyRequirement.class,
                    new RequirementListener.Context(Map.of(
                            MakeHoneyRequirement.QUANTITY, honey
                    ))
            );
        }
    }

    /**
     * The player's bag capacity, scaled by the {@code capacity-multiplier} stat.
     *
     * <pre>
     * effectiveCapacity = capacity * (1 + capacityMultiplier)
     * </pre>
     *
     * {@code capacity} is a flat amount and the multiplier a share of it, so a player without the
     * multiplier keeps the plain stat value.
     *
     * @param simulatorPlayer the player whose capacity is read
     * @return the pollen the player's bag holds at most
     */
    public BigNumber getCapacity(BeeSwarmPlayer simulatorPlayer) {
        BigNumber capacityMultiplier = simulatorPlayer.getStatValue(BeeSwarmStats.CAPACITY_MULTIPLIER).add(1);
        return simulatorPlayer.getStatValue(BeeSwarmStats.CAPACITY).multiply(capacityMultiplier);
    }

    /**
     * @return {@code capacity * (1 + capacityMultiplier) - currentPollen}: how much more pollen the
     * player's bag takes, zero or less once it is full
     */
    public BigNumber getFreeSpace(BeeSwarmPlayer simulatorPlayer) {
        return getCapacity(simulatorPlayer)
                .subtract(simulatorPlayer.requireResource(POLLEN_RESOURCE).getValue());
    }

    private static class VisualData {

        private final long initTime;
        private BigNumber pollen;
        private BigNumber honey;

        public VisualData() {
            this.initTime = System.currentTimeMillis();
            this.pollen = BigNumber.ZERO;
            this.honey = BigNumber.ZERO;
        }

        public boolean shouldMerge() {
            return System.currentTimeMillis() < initTime + MERGE_WINDOW;
        }

        public void merge(BigNumber pollen, BigNumber honey) {
            this.pollen = this.pollen.add(pollen);
            this.honey = this.honey.add(honey);
        }

    }

}
