package dev.matswuuu.simulator.beeswarm.sprout;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.pollen.PollenCollectListener;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutDefinition;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBean;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.CooldownUtils;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.world.WorldVectors;
import dev.matswuuu.world.zone.WorldZone;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.reactiveprogress.IReactiveProgressManager;
import gg.cristalix.wada.component.reactiveprogress.data.type.WorldReactiveProgress;
import gg.cristalix.wada.math.V3;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class SproutService implements PollenCollectListener {

    private final ConfigSupplier<SproutConfig> sproutConfig;
    private final SimulatorWorldService worldService;
    private final FieldService fieldService;
    private final IReactiveProgressManager progressManager = Wada.get().getReactiveProgressManager();

    /**
     * key = field name. The sprout that is currently planted on the field, if any; a new spawn
     * replaces the one already there.
     */
    private final Map<String, Sprout> sprouts = new HashMap<>();

    public SproutService(ConfigSupplier<SproutConfig> sproutConfig,
                         SimulatorWorldService worldService,
                         FieldService fieldService) {
        this.sproutConfig = sproutConfig;
        this.worldService = worldService;
        this.fieldService = fieldService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer,
                          BigNumber pollen,
                          BigNumber finalPollen,
                          BigNumber honey) {
        Player player = simulatorPlayer.getPlayer();
        fieldService.getFieldAt(player.getLocation())
                .flatMap(this::getSprout)
                .ifPresent(sprout -> damage(sprout, pollen));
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
     * Spawns a sprout for the field, planted from the sprout bean. The definition is picked at random
     * with {@link SproutDefinition#getSpawnProbability()} as its weight, and the pasted structure
     * comes from {@link #pasteStructure(SproutDefinition, Field)}.
     *
     * @throws IllegalStateException if a sprout is already planted on the field
     */
    public Sprout spawnSprout(SproutBean bean, Field field) {
        if (sprouts.containsKey(field.getName())) {
            throw new IllegalStateException("A sprout is already planted on field: %s".formatted(field.getName()));
        }

        var picker = new WeightedRandomPicker<>(
                sproutConfig.get().getSprouts(), SproutDefinition::getSpawnProbability);
        SproutDefinition definition = picker.pick();
        Set<Location> blocks = pasteStructure(definition, field);

        Sprout sprout = generate(definition, field);
        sprout.setBlocks(blocks);
        sprouts.put(field.getName(), sprout);
        spawnHealthBar(definition, field, sprout);

        return sprout;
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
     * Removes the sprout planted on the field and its health bar, if any.
     */
    public void removeSprout(Field field) {
        Sprout sprout = sprouts.remove(field.getName());
        progressManager.remove(sprout.getHealthBar());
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
     * Updates the sprout's health and syncs its health bar. Removes the sprout when its health
     * reaches zero or below.
     */
    public void setHealth(Sprout sprout, BigNumber health) {
        sprout.setHealth(health);
        if (health.lessThanOrEqual(BigNumber.ZERO)) {
            removeSprout(sprout);
            return;
        }

        CooldownUtils.execute(sprout.getId().toString(), () -> {
            WorldReactiveProgress bar = sprout.getHealthBar();
            progressManager.setProgress(bar, sprout.getHealth().toDouble(), sprout.getMaxHealth().toDouble());
            progressManager.setText(bar, sprout.getHealth().getFormatted() + " / " + sprout.getMaxHealth().getFormatted());
        }, 1, TimeUnit.SECONDS);
    }

    private void removeSprout(Sprout sprout) {
        sprouts.values().removeIf(value -> value == sprout);
        if (sprout.getHealthBar() != null) {
            progressManager.remove(sprout.getHealthBar());
        }
    }

    /**
     * Damages the sprout by {@code amount} and syncs its health bar.
     */
    public void damage(Sprout sprout, BigNumber amount) {
        if (sprout.getHealth().lessThanOrEqual(BigNumber.ZERO)) {
            return;
        }
        BigNumber newHealth = sprout.getHealth().subtract(amount);
        if (newHealth.lessThan(BigNumber.ZERO)) {
            newHealth = BigNumber.ZERO;
        }
        setHealth(sprout, newHealth);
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
                .scale(4)
                .size(new V3(530, 72))
                .build();
        progressManager.add(bar);
        sprout.setHealthBar(bar);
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
