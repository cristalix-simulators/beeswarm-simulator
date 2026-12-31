package dev.matswuuu.simulator.beeswarm.instantconverter;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.instantconverter.config.InstantConverterConfig;
import dev.matswuuu.simulator.beeswarm.instantconverter.config.InstantConverterDefinition;
import dev.matswuuu.simulator.beeswarm.instantconverter.config.InstantConverterZoneProperties;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.pollen.PollenConversionService;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.UseItemRequirement;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;
import dev.matswuuu.simulator.util.TimeUtils;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.world.holder.MetadataHolder;
import gg.cristalix.wada.component.zone.data.Zone;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Converts all the pollen in a player's bag into honey at once, with a bonus on top, paid either at
 * a converter zone or with an {@link InstantConverter} item, told apart by the item name being
 * {@code null} for a zone.
 *
 * <p>A converter zone is any Wada zone whose metadata has {@code instant-converter: true}; what it
 * costs and its bonus come from {@link InstantConverterZoneProperties}. An item costs one of
 * itself, and its bonus comes from its {@link InstantConverterDefinition}.
 *
 * <p>After converting at a zone the player waits {@link InstantConverterZoneProperties#getCooldown()}
 * before converting at that same zone again; every zone has its own cooldown, tracked by
 * {@link BeeSwarmPlayer#getInstantConverterCooldownEnds()} under {@link #getZoneId the zone's id}.
 * Item conversions have no cooldown.
 *
 * <pre>
 * honey = pollen * (1 + conversionMultiplier) * (1 + bonusHoneyPercent)
 * </pre>
 */
@Slf4j
public class InstantConverterService {

    public static final String ZONE_METADATA_KEY = "instant-converter";

    private final BeeSwarmPlayerService playerService;
    private final GameObjectService gameObjectService;
    private final PollenConversionService pollenConversionService;
    private final RequirementService requirementService;
    private final ConfigSupplier<InstantConverterConfig> instantConverterConfig;

    public InstantConverterService(BeeSwarmPlayerService playerService,
                                   GameObjectService gameObjectService,
                                   PollenConversionService pollenConversionService,
                                   RequirementService requirementService,
                                   ConfigSupplier<InstantConverterConfig> instantConverterConfig) {
        this.playerService = playerService;
        this.gameObjectService = gameObjectService;
        this.pollenConversionService = pollenConversionService;
        this.requirementService = requirementService;
        this.instantConverterConfig = instantConverterConfig;
    }

    /**
     * @return whether the zone's metadata has {@code instant-converter} set to {@code true}
     */
    public static boolean isConverterZone(MetadataHolder zone) {
        return zone.hasMetadata(ZONE_METADATA_KEY) && zone.getBoolean(ZONE_METADATA_KEY);
    }

    /**
     * @return the converter zone the player stands in, as tracked by Wada's server-side collision
     * check, so a client cannot confirm a zone conversion from afar
     */
    public static Optional<Zone> findConverterZone(UUID playerId) {
        return Wada.get().getZoneManager().getZonesById().values().stream()
                .filter(zone -> isConverterZone(zone) && zone.getCollisionPlayers().contains(playerId))
                .findFirst();
    }

    /**
     * The id a zone's cooldown is saved under, stable across restarts: the zone's configured
     * {@code key}, or its world and block position if it has none. Wada's zone UUID is random on
     * every start, so it cannot be used.
     */
    public static String getZoneId(Zone zone) {
        if (!zone.getKey().isBlank()) return zone.getKey();

        Location location = zone.getLocation();
        return String.format("%s:%d:%d:%d", location.getWorld().getName(),
                location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    /**
     * Previews a conversion of everything in the bag, without converting.
     *
     * <p>A zone conversion costs the configured {@link InstantConverterZoneProperties#getPrice() price}
     * and gives the zone's bonus. An item conversion costs one of the item and gives the bonus of its
     * {@link InstantConverterDefinition}.
     *
     * @param itemName the {@link InstantConverter} item used, {@code null} for a converter zone
     * @return the preview, empty if {@code itemName} is {@code null} and the player stands in no
     * converter zone, or {@code itemName} does not name an instant converter
     */
    public Optional<Offer> getOffer(BeeSwarmPlayer simulatorPlayer, @Nullable String itemName) {
        double bonusHoneyPercent;
        Map<String, Long> priceByName;
        String zoneId = null;
        long cooldownLeftMillis = 0;
        if (itemName == null) {
            Optional<Zone> zone = findConverterZone(simulatorPlayer.getId());
            if (zone.isEmpty()) return Optional.empty();

            InstantConverterZoneProperties properties = instantConverterConfig.get().getZone();
            bonusHoneyPercent = properties.getBonusHoneyPercent();
            priceByName = properties.getPrice();
            zoneId = getZoneId(zone.get());
            long cooldownEnd = simulatorPlayer.getInstantConverterCooldownEnds().getOrDefault(zoneId, 0L);
            cooldownLeftMillis = Math.max(0, cooldownEnd - System.currentTimeMillis());
        } else {
            Optional<InstantConverterDefinition> definition = gameObjectService.getDefinition(itemName)
                    .filter(InstantConverterDefinition.class::isInstance)
                    .map(InstantConverterDefinition.class::cast);
            if (definition.isEmpty()) return Optional.empty();

            bonusHoneyPercent = definition.get().getBonusHoneyPercent();
            priceByName = Map.of(itemName, 1L);
        }

        SimulatorPlayerInventory inventory = simulatorPlayer.getInventory();
        List<GameObject> price = new ArrayList<>();
        List<GameObject> balance = new ArrayList<>();
        for (Map.Entry<String, Long> entry : priceByName.entrySet()) {
            String name = entry.getKey();
            price.add(createCountable(name, new BigNumber(entry.getValue())));
            balance.add(inventory.getItem(name).orElseGet(() -> createCountable(name, BigNumber.ZERO)));
        }

        BigNumber pollen = pollenConversionService.getPollen(simulatorPlayer).atLeast(BigNumber.ZERO);
        BigNumber honey = getHoney(simulatorPlayer, pollen, bonusHoneyPercent);
        return Optional.of(new Offer(itemName, zoneId, pollen, honey, bonusHoneyPercent, price, balance, cooldownLeftMillis));
    }

    private BigNumber getHoney(BeeSwarmPlayer simulatorPlayer, BigNumber pollen, double bonusHoneyPercent) {
        return pollenConversionService.getHoney(simulatorPlayer, pollen)
                .multiply(1 + bonusHoneyPercent);
    }

    /**
     * Pays for and converts everything in the bag, notifying the player of the outcome. Nothing is
     * paid if the conversion is refused: the player left the converter zone, the zone is on cooldown,
     * the player no longer owns the item, cannot pay, or has no pollen.
     *
     * @param itemName the {@link InstantConverter} item used, {@code null} for a converter zone
     * @return whether the pollen was converted
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public boolean convert(BeeSwarmPlayer simulatorPlayer, @Nullable String itemName) {
        Optional<Offer> offer = getOffer(simulatorPlayer, itemName);
        if (offer.isEmpty()) {
            NotificationService.fail(simulatorPlayer, itemName == null
                    ? "§cВы отошли от мгновенного конвертера!"
                    : "§cУ вас нет этого предмета!");
            return false;
        }

        if (offer.get().cooldownLeftMillis() > 0) {
            NotificationService.fail(simulatorPlayer, String.format("§cМгновенный конвертер перезаряжается! Осталось §f%s",
                    TimeUtils.formatDuration(TimeUnit.MILLISECONDS, offer.get().cooldownLeftMillis())));
            return false;
        }

        if (offer.get().pollen().lessThanOrEqual(BigNumber.ZERO)) {
            NotificationService.fail(simulatorPlayer, "§cВ вашем рюкзаке нет пыльцы для конвертации!");
            return false;
        }

        List<Map.Entry<GameObject, BigNumber>> payment = new ArrayList<>();
        SimulatorPlayerInventory inventory = simulatorPlayer.getInventory();
        for (GameObject price : offer.get().price()) {
            BigNumber required = ((CountableItem) price).getQuantity();
            GameObject owned = inventory.getItem(price.getName()).orElse(null);
            if (owned == null || ((CountableItem) owned).getQuantity().lessThan(required)) {
                NotificationService.fail(simulatorPlayer, SimulatorI18n.COMMON_INSUFFICIENT_RESOURCES);
                return false;
            }
            payment.add(Map.entry(owned, required));
        }

        for (Map.Entry<GameObject, BigNumber> entry : payment) {
            // Raw: the item is only known to be a countable GameObject at runtime, see ShopService#buy
            ((SimulatorPlayerService) playerService).takeItem(simulatorPlayer, entry.getKey(), entry.getValue());
        }

        double bonusHoneyPercent = offer.get().bonusHoneyPercent();
        BigNumber pollen = pollenConversionService.takePollen(simulatorPlayer, offer.get().pollen());
        BigNumber honey = getHoney(simulatorPlayer, pollen, bonusHoneyPercent);
        pollenConversionService.addHoney(simulatorPlayer, honey);

        if (itemName == null) {
            Duration cooldown = instantConverterConfig.get().getZone().getCooldown();
            simulatorPlayer.getInstantConverterCooldownEnds()
                    .put(offer.get().zoneId(), System.currentTimeMillis() + cooldown.toMillis());
        } else {
            requirementService.callListeners(
                    simulatorPlayer,
                    UseItemRequirement.class,
                    new RequirementListener.Context(Map.of(
                            UseItemRequirement.QUANTITY, new BigNumber(1),
                            UseItemRequirement.ITEM_NAME, itemName
                    ))
            );
        }

        NotificationService.success(simulatorPlayer,
                String.format("§aПыльца §f%s §aпревращена в §f%s §aмёда!",
                        pollen.getFormatted(), honey.getFormatted()));
        log.info("Instantly converted pollen. playerId={}, itemName={}, pollen={}, honey={}, bonusHoneyPercent={}",
                simulatorPlayer.getId(), itemName, pollen, honey, bonusHoneyPercent);
        return true;
    }

    private GameObject createCountable(String name, BigNumber quantity) {
        GameObject gameObject = gameObjectService.create(name);
        if (!(gameObject instanceof CountableItem countableItem)) {
            throw new IllegalStateException("Instant converter price %s is not a countable item".formatted(name));
        }

        countableItem.setQuantity(quantity);
        return gameObject;
    }

    /**
     * A previewed conversion of everything in the bag.
     *
     * @param itemName the {@link InstantConverter} item used, {@code null} for a converter zone
     * @param zoneId   the {@link #getZoneId id} of the converter zone, {@code null} for an item
     * @param honey    honey made, the bonus included
     * @param price    countable items paying for it, each carrying its required quantity
     * @param balance  the player's own stack of each {@code price} item, at zero quantity if none
     * @param cooldownLeftMillis how long until the zone can convert again, {@code 0} if it can now
     *                           or for an item
     */
    public record Offer(@Nullable String itemName,
                        @Nullable String zoneId,
                        BigNumber pollen,
                        BigNumber honey,
                        double bonusHoneyPercent,
                        List<GameObject> price,
                        List<GameObject> balance,
                        long cooldownLeftMillis) {
    }

}
