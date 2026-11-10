package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.buff.Buff;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.visual.VisualObjectService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * Places the mark of a collected token on a random flower of the field the token lies on, or at the
 * token itself if it lies off a field, and gives the owner its stats while they stand in it.
 *
 * <p>A mark covers {@link MarkAbility#getSize() size} blocks around its flower on x and z and
 * {@value #MARK_HEIGHT} blocks up from it. It lasts {@link MarkAbility#getDuration() duration} plus
 * {@link MarkAbility#getPerLevelDuration() perLevelDuration} per level of the bee that spawned it.
 * It is drawn as a {@link MarkZoneModel}, seen by the owner only, until it expires.
 *
 * <p>Every {@value #TICKS_INTERVAL} ticks, the owner gets one buff per mark ability, named after it,
 * with one stack per mark of that ability they stand in, up to
 * {@link MarkAbility#getMaxStacks() maxStacks}. The buff is removed as soon as they stand in none.
 * Marks are runtime only and are removed when the owner leaves.
 */
@Slf4j
public class MarkAbilityHandler implements BeeAbilityHandler<MarkAbility> {

    public static final long TICKS_INTERVAL = 5;

    private static final double MARK_HEIGHT = 3;
    private static final double BLOCK_HALF_WIDTH = 0.5;

    private final FieldService fieldService;
    private final StatService statService;
    private final VisualObjectService visualObjectService;

    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = owner id
     */
    private final Map<UUID, List<Mark>> marks = new HashMap<>();
    /**
     * key = owner id, then ability name, value = the stacks of the buff the owner has
     */
    private final Map<UUID, Map<String, Integer>> appliedStacks = new HashMap<>();

    public MarkAbilityHandler(FieldService fieldService,
                              StatService statService,
                              VisualObjectService visualObjectService) {
        this.fieldService = fieldService;
        this.statService = statService;
        this.visualObjectService = visualObjectService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<MarkAbility> token) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null) return;

        MarkAbility ability = token.getAbility();
        Location center = pickCenter(token.getLocation());
        center.setYaw(random.nextFloat() * 360);
        long lifetime = ability.getDuration().toMillis()
                + ability.getPerLevelDuration().toMillis() * token.getBee().getLevel();
        long expireTime = System.currentTimeMillis() + lifetime;

        MarkZoneModel model = new MarkZoneModel(center, ability.getSize(), MARK_HEIGHT, ability.getMarkModelDisplay());
        model.getWhoCanView().add(simulatorPlayer.getId());
        visualObjectService.addVisualObjects(model);

        Mark mark = new Mark(simulatorPlayer, ability, center, ability.getSize() / 2, expireTime, model);
        marks.computeIfAbsent(simulatorPlayer.getId(), _ -> new ArrayList<>()).add(mark);

        updateBuffs(simulatorPlayer, player, marks.get(simulatorPlayer.getId()));
    }

    /**
     * @return the middle of the bottom of a random flower block of the field at the location, or the
     * location itself if it is off a field
     */
    private Location pickCenter(Location location) {
        Field field = fieldService.getFieldAt(location).orElse(null);
        if (field == null || field.getFlowers().isEmpty()) return location.clone();

        List<Flower> flowers = List.copyOf(field.getFlowers().values());
        Flower flower = flowers.get(random.nextInt(flowers.size()));
        return flower.getBlock().getLocation().add(BLOCK_HALF_WIDTH, 0, BLOCK_HALF_WIDTH);
    }

    /**
     * Removes the expired marks and updates the mark buffs of every owner.
     *
     * <p>A failure is contained to its owner, so it does not stall everyone else's marks.
     */
    public void tick() {
        long now = System.currentTimeMillis();
        for (UUID ownerId : List.copyOf(marks.keySet())) {
            List<Mark> ownerMarks = marks.get(ownerId);
            BeeSwarmPlayer simulatorPlayer = ownerMarks.getFirst().simulatorPlayer;
            try {
                tickOwner(simulatorPlayer, ownerMarks, now);
            } catch (Exception exception) {
                log.error("Failed to tick marks. playerId={}", ownerId, exception);
            }
        }
    }

    private void tickOwner(BeeSwarmPlayer simulatorPlayer, List<Mark> ownerMarks, long now) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null || !player.isOnline()) {
            stop(simulatorPlayer);
            return;
        }

        ownerMarks.removeIf(mark -> {
            if (mark.expireTime > now) return false;
            visualObjectService.removeVisualObjects(mark.model);
            return true;
        });
        updateBuffs(simulatorPlayer, player, ownerMarks);
        if (ownerMarks.isEmpty()) {
            marks.remove(simulatorPlayer.getId());
        }
    }

    /**
     * Gives the owner a buff per mark ability with as many stacks as marks of it they stand in, and
     * removes the buffs of the abilities they stand in no mark of. A buff whose stacks did not change
     * is left as it is.
     */
    private void updateBuffs(BeeSwarmPlayer simulatorPlayer, Player player, List<Mark> ownerMarks) {
        Location location = player.getLocation();
        Map<String, Integer> counts = new HashMap<>();
        Map<String, MarkAbility> abilities = new HashMap<>();
        for (Mark mark : ownerMarks) {
            if (!mark.contains(location)) continue;
            String name = mark.ability.getName();
            counts.merge(name, 1, Integer::sum);
            abilities.putIfAbsent(name, mark.ability);
        }

        Map<String, Integer> applied = appliedStacks.computeIfAbsent(simulatorPlayer.getId(), _ -> new HashMap<>());
        Set<String> names = new HashSet<>(applied.keySet());
        names.addAll(counts.keySet());
        for (String name : names) {
            MarkAbility ability = abilities.get(name);
            int stacks = ability == null ? 0 : Math.min(counts.get(name), ability.getMaxStacks());
            if (applied.getOrDefault(name, 0) == stacks) continue;

            if (stacks == 0) {
                applied.remove(name);
                simulatorPlayer.removeBuff(name);
            } else {
                applied.put(name, stacks);
                // Never expires on its own: the buff is removed when the owner leaves the marks.
                simulatorPlayer.putBuff(name, Buff.permanent(
                        ability.getDisplayName(), ability.getBuffTextureDisplay(), stacks, createStats(ability, stacks)));
            }
        }

        if (applied.isEmpty()) {
            appliedStacks.remove(simulatorPlayer.getId());
        }
    }

    private List<Stat> createStats(MarkAbility ability, int stacks) {
        return ability.getStats().entrySet().stream()
                .map(e -> {
                    Stat stat = statService.requireStatDefinition(e.getKey()).createStat();
                    stat.setValue(e.getValue() * stacks);
                    return stat;
                })
                .toList();
    }

    @Override
    public void stop(BeeSwarmPlayer simulatorPlayer) {
        List<Mark> ownerMarks = marks.remove(simulatorPlayer.getId());
        if (ownerMarks != null) {
            ownerMarks.forEach(mark -> visualObjectService.removeVisualObjects(mark.model));
        }

        Map<String, Integer> applied = appliedStacks.remove(simulatorPlayer.getId());
        if (applied != null) {
            applied.keySet().forEach(simulatorPlayer::removeBuff);
        }
    }

    private static final class Mark {

        private final BeeSwarmPlayer simulatorPlayer;
        private final MarkAbility ability;
        /**
         * The middle of the bottom of the mark.
         */
        private final Location center;
        private final double halfSize;
        /**
         * The epoch millis the mark disappears at.
         */
        private final long expireTime;
        private final MarkZoneModel model;

        private Mark(BeeSwarmPlayer simulatorPlayer,
                     MarkAbility ability,
                     Location center,
                     double halfSize,
                     long expireTime,
                     MarkZoneModel model) {
            this.simulatorPlayer = simulatorPlayer;
            this.ability = ability;
            this.center = center;
            this.halfSize = halfSize;
            this.expireTime = expireTime;
            this.model = model;
        }

        private boolean contains(Location location) {
            double dy = location.getY() - center.getY();
            return location.getWorld() == center.getWorld()
                    && Math.abs(location.getX() - center.getX()) <= halfSize
                    && Math.abs(location.getZ() - center.getZ()) <= halfSize
                    && dy >= 0 && dy <= MARK_HEIGHT;
        }

    }

}
