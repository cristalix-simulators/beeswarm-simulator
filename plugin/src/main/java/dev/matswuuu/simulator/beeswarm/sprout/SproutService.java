package dev.matswuuu.simulator.beeswarm.sprout;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.pollen.PollenCollectListener;
import dev.matswuuu.simulator.beeswarm.requirement.config.DestroySproutRequirement;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutDefinition;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBean;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.notification.Notification;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;
import dev.matswuuu.simulator.util.CooldownUtils;
import dev.matswuuu.simulator.util.NumberUtils;
import dev.matswuuu.simulator.util.PlayerUtils;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionService;
import dev.matswuuu.world.WorldVectors;
import dev.matswuuu.world.zone.Cube;
import dev.matswuuu.world.zone.Cylinder;
import dev.matswuuu.world.zone.Polygon;
import dev.matswuuu.world.zone.WorldZone;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.reactiveprogress.data.type.WorldReactiveProgress;
import gg.cristalix.wada.math.V3;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class SproutService implements PollenCollectListener {

    /** How often {@link #tick()} checks for sprouts whose lifetime is over. */
    public static final long TICKS_INTERVAL = 20;

    /** How many blocks the field's zone is raised by for tracking the players on the sprout's field. */
    private static final double ZONE_EXTRA_HEIGHT = 10;

    private final ConfigSupplier<SproutConfig> sproutConfig;
    private final SimulatorWorldService worldService;
    private final FieldService fieldService;
    private final BeeSwarmPlayerService playerService;
    private final GameObjectService gameObjectService;
    private final ZoneIntersectionService zoneIntersectionService;
    private final RequirementService requirementService;

    /**
     * key = field name. The sprout that is currently planted on the field, if any; a new spawn
     * replaces the one already there.
     */
    private final Map<String, Sprout> sprouts = new HashMap<>();
    /** Epoch millis of the next {@link SproutConfig#getRandomSpawnInterval() random spawn}. */
    private long nextRandomSpawnMillis;

    public SproutService(ConfigSupplier<SproutConfig> sproutConfig,
                         SimulatorWorldService worldService,
                         FieldService fieldService,
                         BeeSwarmPlayerService playerService,
                         GameObjectService gameObjectService,
                         ZoneIntersectionService zoneIntersectionService,
                         RequirementService requirementService) {
        this.sproutConfig = sproutConfig;
        this.worldService = worldService;
        this.fieldService = fieldService;
        this.playerService = playerService;
        this.gameObjectService = gameObjectService;
        this.zoneIntersectionService = zoneIntersectionService;
        this.requirementService = requirementService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer,
                          BigNumber pollen,
                          BigNumber finalPollen,
                          BigNumber honey) {
        Player player = simulatorPlayer.getPlayer();
        fieldService.getFieldAt(player.getLocation())
                .flatMap(this::getSprout)
                .ifPresent(sprout -> damage(sprout, simulatorPlayer, pollen));
    }

    /**
     * Removes every sprout whose lifetime is over, without rewards, and tells all players it withered.
     * Then spawns a random sprout once {@link SproutConfig#getRandomSpawnInterval()} has passed.
     */
    public void tick() {
        long now = System.currentTimeMillis();
        removeExpired(now);
        tickRandomSpawn(now);
    }

    /**
     * Spawns a sprout without a summoner on a random allowed field that has no sprout yet, every
     * {@link SproutConfig#getRandomSpawnInterval()}. The first spawn comes one interval after startup;
     * when every allowed field is taken, the spawn is skipped until the next interval.
     *
     * <p>Only definitions whose {@link SproutDefinition#getSpawnTime()} contains the current time of
     * day of the field's world take part in the roll; when none does, the spawn is skipped too.
     */
    private void tickRandomSpawn(long now) {
        long interval = sproutConfig.get().getRandomSpawnInterval().toMillis();
        if (nextRandomSpawnMillis == 0) {
            nextRandomSpawnMillis = now + interval;
            return;
        }
        if (now < nextRandomSpawnMillis) {
            return;
        }
        nextRandomSpawnMillis = now + interval;

        List<Field> candidates = fieldService.getFields().stream()
                .filter(this::isAllowedField)
                .filter(field -> !sprouts.containsKey(field.getName()))
                .toList();
        if (candidates.isEmpty()) {
            return;
        }
        Field field = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));

        long dayTime = Math.floorMod(field.getZone().getWorld().getTime(), 24000L);
        List<SproutDefinition> definitions = sproutConfig.get().getSprouts().stream()
                .filter(definition -> definition.canSpawnAt(dayTime))
                .toList();
        if (definitions.isEmpty()) {
            return;
        }
        spawnSprout(definitions, field, null);
    }

    private void removeExpired(long now) {
        List<Map.Entry<String, Sprout>> expired = sprouts.entrySet().stream()
                .filter(entry -> entry.getValue().getRemoveTimeMillis() <= now)
                .toList();
        for (Map.Entry<String, Sprout> entry : expired) {
            Sprout sprout = entry.getValue();
            removeSprout(sprout);
            notifyExpire(sprout, entry.getKey());
        }
    }

    private void notifyExpire(Sprout sprout, String fieldName) {
        String fieldDisplayName = fieldService.getField(fieldName)
                .map(Field::getDisplayName)
                .orElse(fieldName);
        String sproutName = getSproutDefinition(sprout.getName())
                .map(definition -> definition.getRarity().getTextColor() + definition.getDisplayName())
                .orElse(sprout.getName());
        NotificationService.broadcast("§7Росток «%s§7» на поле «§e%s§7» завял!",
                sproutName, fieldDisplayName);
    }

    public Optional<SproutDefinition> getSproutDefinition(String name) {
        return sproutConfig.get().getSprouts().stream()
                .filter(definition -> definition.getName().equals(name))
                .findFirst();
    }

    public SproutDefinition requireSproutDefinition(String name) {
        return getSproutDefinition(name)
                .orElseThrow(() -> new IllegalStateException("Unknown sprout: %s".formatted(name)));
    }

    /**
     * Whether sprouts can be planted on the field, that is, it is not one of
     * {@link SproutConfig#getDisallowedFields()}.
     */
    public boolean isAllowedField(Field field) {
        return !sproutConfig.get().getDisallowedFields().contains(field.getName());
    }

    /**
     * Spawns a sprout for the field, planted from the sprout bean. The definition is picked at random
     * with {@link SproutDefinition#getSpawnProbability()} as its weight, and the pasted structure
     * comes from {@link #pasteStructure(SproutDefinition, Field)}.
     *
     * @param bean       the planted bean, or {@code null} for a sprout that grew by itself
     * @param summonerId id of the player who planted the bean, or {@code null} when nobody did
     * @throws IllegalStateException if sprouts cannot be planted on the field, or one is already planted on it
     */
    public Sprout spawnSprout(SproutBean bean, Field field, UUID summonerId) {
        return spawnSprout(sproutConfig.get().getSprouts(), field, summonerId);
    }

    /**
     * Spawns a sprout for the field, picked at random from {@code definitions} with
     * {@link SproutDefinition#getSpawnProbability()} as its weight.
     */
    private Sprout spawnSprout(Collection<SproutDefinition> definitions, Field field, UUID summonerId) {
        if (!isAllowedField(field)) {
            throw new IllegalStateException("Sprouts cannot be planted on field: %s".formatted(field.getName()));
        }
        if (sprouts.containsKey(field.getName())) {
            throw new IllegalStateException("A sprout is already planted on field: %s".formatted(field.getName()));
        }

        var picker = new WeightedRandomPicker<>(definitions, SproutDefinition::getSpawnProbability);
        SproutDefinition definition = picker.pick();
        Sprout sprout = generate(definition, field);
        sprout.setSummonerId(summonerId);

        Set<Location> blocks = pasteStructure(definition, field);
        sprout.setBlocks(blocks);

        spawnHealthBar(definition, field, sprout);
        spawnDamageScoreboard(definition, field, sprout);

        sprouts.put(field.getName(), sprout);
        notifySpawn(definition, field, summonerId);

        return sprout;
    }

    private void notifySpawn(SproutDefinition definition, Field field, UUID summonerId) {
        BeeSwarmPlayer summoner = summonerId == null ? null : SimulatorPlayer.get(summonerId);
        String sproutName = definition.getRarity().getTextColor() + definition.getDisplayName();
        if (summoner == null || summoner.getPlayer() == null) {
            NotificationService.broadcast("§7На поле §e«%s»§7 вырос росток «%s§7»!",
                    field.getDisplayName(), sproutName);
        } else {
            NotificationService.broadcast("§7%s§7 посадил росток %s§7 на поле «§e%s§7»!",
                    PlayerUtils.getDisplayName(summoner.getPlayer()), sproutName, field.getDisplayName());
        }
    }

    /**
     * Generates a random sprout from the definition, rolled for the field.
     *
     * <p>The health is drawn from the definition's {@code health} range and the field's rewards from
     * {@link SproutDefinition#getFieldRewards()} are merged on top of the shared rewards.
     */
    public Sprout generate(SproutDefinition definition, Field field) {
        Sprout sprout = new Sprout();
        sprout.setName(definition.getName());
        sprout.setHealth(definition.getHealth().random());
        sprout.setMaxHealth(sprout.getHealth());
        sprout.setRemoveTimeMillis(System.currentTimeMillis() + definition.getLifetime().toMillis());

        Set<SproutReward> rewards = new HashSet<>(definition.getRewards());
        Set<SproutReward> fieldRewards = definition.getFieldRewards().get(field.getName());
        if (fieldRewards != null) {
            rewards.addAll(fieldRewards);
        }
        sprout.setRewards(rewards);
        return sprout;
    }

    /**
     * Removes the sprout planted on the field, its health bar and its damage scoreboard, if any.
     */
    public void removeSprout(Field field) {
        Sprout sprout = sprouts.get(field.getName());
        if (sprout != null) {
            removeSprout(sprout);
        }
    }

    /**
     * The sprout currently planted on the field, if any.
     */
    public Optional<Sprout> getSprout(Field field) {
        return Optional.ofNullable(sprouts.get(field.getName()));
    }

    /**
     * The planted sprout whose structure contains the block, if any.
     */
    public Optional<Sprout> getSprout(Block block) {
        Location location = block.getLocation();
        return sprouts.values().stream()
                .filter(sprout -> sprout.getBlocks().contains(location))
                .findFirst();
    }

    /**
     * Updates the sprout's health and syncs its health bar. Removes the sprout, grants its rewards
     * and counts it towards {@link DestroySproutRequirement} when its health reaches zero or below.
     */
    public void setHealth(Sprout sprout, BigNumber health) {
        sprout.setHealth(health);
        if (health.lessThanOrEqual(BigNumber.ZERO)) {
            removeSprout(sprout);
            grantRewards(sprout);
            notifyDefeat(sprout);
            creditDestroy(sprout);
            return;
        }

        CooldownUtils.execute(sprout.getId().toString(), () -> {
            WorldReactiveProgress bar = sprout.getHealthBar();
            String text = sprout.getHealth().getFormatted() + " / " + sprout.getMaxHealth().getFormatted();
            double progress = sprout.getHealth().toDouble();
            double maxProgress = sprout.getMaxHealth().toDouble();
            Wada.get().getReactiveProgressManager().setProgress(bar, progress, maxProgress, text);
        }, 1, TimeUnit.SECONDS);
    }

    private void removeSprout(Sprout sprout) {
        sprouts.values().removeIf(value -> value == sprout);
        for (Location location : sprout.getBlocks()) {
            location.getBlock().setTypeAndDataFast(Material.AIR.getId(), (byte) 0);
        }
        Wada.get().getReactiveProgressManager().remove(sprout.getHealthBar());
        zoneIntersectionService.removeListener(sprout.getZoneListener());
        sprout.getDamageScoreboard().remove();
    }

    /**
     * Damages the sprout by {@code amount} on behalf of the player and syncs its health bar. Only the
     * damage the sprout could still take is credited to the player.
     */
    public void damage(Sprout sprout, BeeSwarmPlayer damager, BigNumber amount) {
        BigNumber health = sprout.getHealth();
        if (health.lessThanOrEqual(BigNumber.ZERO)) {
            return;
        }
        BigNumber dealt = amount.atMost(health);
        sprout.getDamageByPlayer().merge(damager.getId(), dealt, BigNumber::add);
        if (sprout.getDamageScoreboard() != null) {
            sprout.getDamageScoreboard().onDamage(damager);
        }
        setHealth(sprout, health.subtract(dealt));
    }

    /**
     * Grants the rewards of the defeated sprout to its {@link SproutConfig#getRewardedDamagers()} top
     * damage dealers. Each of them rolls the sprout's rewards independently;
     * {@link SproutConfig#getSummonerShare()} of every rolled quantity goes to the summoner and the
     * rest to the damage dealer.
     *
     * <p>Without a summoner, or with one who is offline, the damage dealer keeps the whole quantity.
     * An offline damage dealer's part is lost, but the summoner still gets their share of it.
     */
    private void grantRewards(Sprout sprout) {
        SproutConfig config = sproutConfig.get();
        List<UUID> topDamagers = sprout.getTopDamagers(config.getRewardedDamagers()).stream()
                .map(Map.Entry::getKey)
                .toList();
        BeeSwarmPlayer summoner = sprout.getSummonerId() == null
                ? null : SimulatorPlayer.get(sprout.getSummonerId());

        for (UUID damagerId : topDamagers) {
            BeeSwarmPlayer damager = SimulatorPlayer.get(damagerId);
            for (SproutReward reward : sprout.getRewards()) {
                if (ThreadLocalRandom.current().nextDouble() >= reward.getProbability()) {
                    continue;
                }

                BigNumber quantity = reward.getQuantity().random();
                BigNumber summonerQuantity = summoner == null
                        ? BigNumber.ZERO : summonerShare(quantity, config.getSummonerShare());
                grantReward(damager, reward.getItemName(), quantity.subtract(summonerQuantity));
                grantReward(summoner, reward.getItemName(), summonerQuantity);
            }
        }
    }

    /**
     * Counts the destroyed sprout towards {@link DestroySproutRequirement} for every online player
     * who damaged it.
     */
    private void creditDestroy(Sprout sprout) {
        for (UUID damagerId : sprout.getDamageByPlayer().keySet()) {
            BeeSwarmPlayer damager = SimulatorPlayer.get(damagerId);
            if (damager == null) {
                continue;
            }

            requirementService.callListeners(
                    damager,
                    DestroySproutRequirement.class,
                    new RequirementListener.Context(Map.of(
                            DestroySproutRequirement.QUANTITY, new BigNumber(1),
                            DestroySproutRequirement.SPROUT_NAME, sprout.getName()
                    ))
            );
        }
    }

    private void notifyDefeat(Sprout sprout) {
        Map<UUID, BigNumber> damageByPlayer = sprout.getDamageByPlayer();

        BigNumber maxHealth = sprout.getMaxHealth();
        SproutDamageScoreboard scoreboard = sprout.getDamageScoreboard();
        SproutDefinition sproutDefinition = requireSproutDefinition(sprout.getName());

        StringJoiner top = new StringJoiner("\n");
        List<Map.Entry<UUID, BigNumber>> topDamagers =
                sprout.getTopDamagers(sproutConfig.get().getRewardedDamagers());
        for (int i = 0; i < topDamagers.size(); i++) {
            Map.Entry<UUID, BigNumber> entry = topDamagers.get(i);
            top.add(String.format("§7%d. %s §7- §a%s §7(%s%%)",
                    i + 1,
                    scoreboard.getName(entry.getKey()),
                    entry.getValue().getFormatted(),
                    NumberUtils.formatPercent(entry.getValue().divide(maxHealth).toDouble())
            ));
        }

        for (Map.Entry<UUID, BigNumber> entry : damageByPlayer.entrySet()) {
            BeeSwarmPlayer damager = SimulatorPlayer.get(entry.getKey());
            if (damager == null) {
                continue;
            }

            String message = String.format(
                    "§7Росток %s«%s»§7 побеждён!\n§7Топ по урону:\n%s\n\n§7Ваш урон: §a%s §7(%s%%)",
                    sproutDefinition.getRarity().getTextColor(),
                    sproutDefinition.getDisplayName(),
                    top,
                    entry.getValue().getFormatted(),
                    NumberUtils.formatPercent(entry.getValue().divide(maxHealth).toDouble())
            );
            Notification notification = new Notification()
                    .setMessage(message)
                    .setStoreInHistory(true);
            NotificationService.send(damager, notification);
        }
    }

    /**
     * {@code shareFraction} of the quantity, rounded to a whole unit at random so that rewards of a
     * single item are shared too: the fraction is the chance of rounding up.
     */
    private BigNumber summonerShare(BigNumber quantity, double shareFraction) {
        double share = quantity.toDouble() * shareFraction;
        double whole = Math.floor(share);
        if (ThreadLocalRandom.current().nextDouble() < share - whole) {
            whole++;
        }
        return new BigNumber(whole);
    }

    private void grantReward(BeeSwarmPlayer simulatorPlayer, String itemName, BigNumber quantity) {
        if (simulatorPlayer == null || quantity.lessThan(1)) {
            return;
        }

        GameObject item = gameObjectService.create(itemName, simulatorPlayer);
        if (item instanceof CountableItem countableItem) {
            countableItem.setQuantity(quantity);
            playerService.addItem(simulatorPlayer, item);
            return;
        }

        long count = quantity.toLong();
        for (long i = 0; i < count; i++) {
            GameObject single = i == 0 ? item : gameObjectService.create(itemName, simulatorPlayer);
            if (!playerService.addItem(simulatorPlayer, single)) {
                return;
            }
        }
    }

    /**
     * Spawns the health bar for the just-planted sprout. The bar sits above the pasted template and
     * reflects the sprout's health as its current/maximum progress.
     */
    private void spawnHealthBar(SproutDefinition definition, Field field, Sprout sprout) {
        WorldZone templateZone = worldService.requireZone(definition.getTemplateZone());
        Block fieldCenter = field.getZone().getCenter().getBlock();
        int barY = fieldCenter.getY()
                + (WorldVectors.floor(templateZone.getMaxVector().getY())
                - WorldVectors.floor(templateZone.getMinVector().getY()))
                + 5;
        Location location = new Location(fieldCenter.getWorld(), fieldCenter.getX() + 0.5,
                barY, fieldCenter.getZ() + 0.5);

        WorldReactiveProgress bar = WorldReactiveProgress.builder()
                .location(location)
                .currentProgress(sprout.getHealth().toDouble())
                .maxProgress(sprout.getMaxHealth().toDouble())
                .text(sprout.getHealth().getFormatted() + " / " + sprout.getMaxHealth().getFormatted())
                .color(Palette.GREEN)
                .lookAtPlayer(true)
                .progressAnimated(false)
                .scale(4)
                .size(new V3(530, 72))
                .build();
        Wada.get().getReactiveProgressManager().add(bar);
        sprout.setHealthBar(bar);
    }

    /**
     * Creates the damage scoreboard of the just-planted sprout and shows it to the players on the
     * field: it appears when they walk onto the field and disappears when they walk off it. The
     * field's zone is raised by {@value #ZONE_EXTRA_HEIGHT} blocks so players jumping or standing on
     * the sprout still count as on the field.
     */
    private void spawnDamageScoreboard(SproutDefinition definition, Field field, Sprout sprout) {
        SproutDamageScoreboard scoreboard = new SproutDamageScoreboard(
                sprout,
                definition.getDisplayName(),
                sproutConfig.get().getRewardedDamagers()
        );
        sprout.setDamageScoreboard(scoreboard);

        WorldZone zone = raiseTop(field.getZone(), ZONE_EXTRA_HEIGHT);
        SproutZoneListener zoneListener = new SproutZoneListener(zone, sprout.getId(), scoreboard);
        sprout.setZoneListener(zoneListener);
        zoneIntersectionService.addListener(zoneListener);
    }

    /**
     * A copy of the zone whose top is raised by {@code height}. A sphere has no top to raise, so it
     * becomes a cube of its raised bounds. The vectors are copied, not shifted: {@code V3#add}
     * mutates, and the field's own zone must stay as it is.
     */
    private static WorldZone raiseTop(WorldZone zone, double height) {
        return switch (zone) {
            case Cylinder cylinder -> new Cylinder(cylinder.getName(), cylinder.getTag(), cylinder.getWorld(),
                    cylinder.getBaseCenterVector(), cylinder.getRadius(),
                    cylinder.getMinY(), cylinder.getMaxY() + height);
            case Polygon polygon -> new Polygon(polygon.getName(), polygon.getTag(), polygon.getWorld(),
                    polygon.getVertexVectors(), polygon.getMinY(), polygon.getMaxY() + height);
            default -> {
                ru.cristalix.core.math.V3 min = zone.getMinVector();
                ru.cristalix.core.math.V3 max = zone.getMaxVector();
                yield new Cube(zone.getName(), zone.getTag(), zone.getWorld(),
                        new ru.cristalix.core.math.V3(min.getX(), min.getY(), min.getZ()),
                        new ru.cristalix.core.math.V3(max.getX(), max.getY() + height, max.getZ()));
            }
        };
    }

    /**
     * Copies the non-air blocks of the definition's {@link SproutDefinition#getTemplateZone() zone} into the
     * field. The template is centered horizontally on the field and its bottom is placed at the
     * field's center Y, so the structure sits on the field instead of sinking into it. Air blocks of
     * the template are skipped, so they do not carve the field.
     *
     * <p>The field zone is used only for its center: larger templates may reach past the field.
     *
     * @return the locations of the pasted blocks
     */
    @SuppressWarnings("deprecation")
    private Set<Location> pasteStructure(SproutDefinition definition, Field field) {
        WorldZone fieldZone = field.getZone();
        Block fieldCenter = fieldZone.getCenter().getBlock();
        int fieldX = fieldCenter.getX();
        int fieldY = fieldCenter.getY();
        int fieldZ = fieldCenter.getZ();

        WorldZone templateZone = worldService.requireZone(definition.getTemplateZone());
        Block templateCenter = templateZone.getCenter().getBlock();
        int midX = templateCenter.getX();
        int baseY = WorldVectors.floor(templateZone.getMinVector().getY());
        int midZ = templateCenter.getZ();

        Set<Location> pasted = new HashSet<>();
        templateZone.forEachBlock(block -> {
            Material material = block.getType();
            if (material == Material.AIR) {
                return;
            }

            Block target = fieldCenter.getWorld().getBlockAt(
                    fieldX + block.getX() - midX,
                    fieldY + block.getY() - baseY,
                    fieldZ + block.getZ() - midZ
            );
            target.setTypeAndDataFast(material.getId(), block.getData());
            pasted.add(target.getLocation());
        });
        return pasted;
    }

}
