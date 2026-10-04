package dev.matswuuu.simulator.beeswarm.entity.mob.enemy;

import dev.matswuuu.simulator.beeswarm.entity.mob.MobType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The registered {@code simulator.beeswarm.mob} config: all nine of the monolith's enemy mobs, in
 * file order.
 *
 * <p>Ported from {@code e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/entity/mob/
 * enemy/EnemyMobConfiguration.java}, whose whole body was one Spring {@code @Bean} returning
 * {@code Map<String, Map.Entry<Class<?>, JsonObject>>} built from {@code mob.enemy}: nine
 * {@code Class.forName} lookups keyed by name, so that
 * {@code EnemyMobManager.onGamePlayerCreate} could {@code objectMapper.readValue} each entry into a
 * per-player mob roster. The map-of-{@code Class}-to-{@code JsonObject} shape has no platform
 * equivalent and no reason to: {@code ConfigurationService} binds one class at one prefix and hands
 * back a live bean, so the catalogue is a list and the index is a method.
 *
 * <h2>What this class does that the monolith's did not, and why it is here anyway</h2>
 *
 * <p>{@link #validate()} is the substitute for the one check the monolith's constructor happened to
 * perform for free. {@code Class.forName} threw for a name that did not resolve, and
 * {@code map.put(name, ...)} silently dropped a <b>duplicate</b> name — the second mob of a pair
 * would vanish with no error, and {@code spawnArea} and {@code enemy-mob/<name>} point lookups
 * would then disagree about which mob a point meant. Both are now boot failures:
 * {@link #getMobsByName()} is only called once a real roster exists, so the duplicate check lives in
 * {@link #validate()}, which the composition root is expected to call (see "Who calls validate").
 *
 * <h2>Who calls {@code validate()}, and the honest answer</h2>
 *
 * <p><b>Nothing yet, and this is recorded rather than hidden.</b> The badge service used to call
 * {@code BssBadgeConfig.validate()} from its own constructor, and it was built in
 * {@code registerBeans()}; it was the only game config to do so, and it is gone with the badge
 * system. There is no mob equivalent because no mob subsystem is wired — that
 * is the finding this slice exists to establish, and it is spelled out in
 * {@link dev.matswuuu.simulator.beeswarm.entity.mob.EnemyMobService}'s class comment and in
 * {@code BssEnemyMobWiringTest}. So the constraints below that {@code reload()} enforces (the
 * {@code @NotNull} and {@code @PositiveOrZero} on each definition) are checked at boot today, and
 * the two {@code validate()} invariants are not, because they are invariants of a roster that does
 * not exist.
 *
 * <h2>The nine, and the file each came from</h2>
 *
 * <p>{@code configs/mob.yml} collapses the monolith's nine {@code mob.enemy} entries out of nine
 * separate files. Two of those files ({@code ant.yml} under {@code mob.ant}, and
 * {@code event/rogue-vicious-bee.yml} under {@code beeswarm.mob.rogue-vicious-bee}) do
 * <b>not</b> appear here: they are the ant family and the event mob, they configure subsystems
 * with no platform counterpart at all, and {@code tools/migrate-configs} keeps them as their own
 * deferred rows rather than pretending this file covers them.
 *
 * @see BssEnemyMobDefinition for the per-entry bean and its drop list
 * @see EnemyMob for the runtime half
 */
@Data
public class EnemyMobConfiguration {

    /**
     * The nine definitions, in {@code configs/mob.yml}'s declaration order.
     *
     * <p>A {@code List} and not a {@code Map<String, ?>}: {@link #getMobsByName()} builds the index
     * on demand, and a bound map would make {@code mob.yml}'s array bind into something the bean
     * never stored — the same argument {@code BssBeeTypeConfig#getBeeTypesByName()} makes.
     */
    @NotEmpty
    private List<@Valid @NotNull BssEnemyMobDefinition> mobs = Collections.emptyList();

    /**
     * The definitions by <b>stored</b> name — {@code spider%1}, not {@code spider} — because that is
     * the key the map's {@code enemy-mob} point is declared under and the key
     * {@link dev.matswuuu.simulator.beeswarm.entity.mob.EnemyMobService} looks a spawn point up by.
     *
     * @throws IllegalStateException if two definitions share a name, which is what
     *                               {@link #validate()} reports
     */
    public Map<String, BssEnemyMobDefinition> getMobsByName() {
        Map<String, BssEnemyMobDefinition> byName = new LinkedHashMap<>();
        for (BssEnemyMobDefinition mob : this.mobs) {
            if (byName.put(mob.getName(), mob) != null) {
                throw new IllegalStateException("Two mobs in simulator.beeswarm.mob are named '"
                        + mob.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

    /**
     * The one definition with this stored name.
     *
     * @throws IllegalStateException naming the mob, if there is no such definition. A named failure
     *                               rather than a {@code null} the caller would dereference inside
     *                               a tick loop, where {@code SafeScheduler.guard} would swallow
     *                               it and skip every other bee and every other player.
     */
    public BssEnemyMobDefinition requireByName(String name) {
        BssEnemyMobDefinition definition = getMobsByName().get(name);
        if (definition == null) {
            throw new IllegalStateException("No mob named '" + name + "' in simulator.beeswarm.mob; "
                    + "it declares " + this.mobs.size() + " mobs");
        }
        return definition;
    }

    /**
     * The structural invariants, checked in one place. See "Who calls validate" above for who
     * calls this today, which is nobody.
     *
     * <ol>
     *   <li><b>Unique stored names.</b> The monolith's {@code HashMap.put} dropped the second of a
     *       pair without a word, and two mobs sharing a name share a spawn point by construction —
     *       so the drop is not a lost definition but two mobs fighting over one location.</li>
     *   <li><b>One render source.</b> The monolith's {@code class:} picked
     *       {@code BedrockEnemyEntity} (a {@code modelPath}) or {@code TexturedEnemyEntity} (a
     *       {@code texturePath}), and its NBT write branched on the <em>interface</em> each
     *       implemented. A definition carrying both, or neither, has no renderable form and the
     *       entity wave would have to guess; here it is a boot failure.</li>
     * </ol>
     *
     * @throws IllegalStateException naming the mob and what is wrong with it
     */
    public void validate() {
        Map<String, BssEnemyMobDefinition> seen = new LinkedHashMap<>();
        for (BssEnemyMobDefinition mob : this.mobs) {
            String name = mob.getName();
            if (seen.put(name, mob) != null) {
                throw new IllegalStateException("Two mobs in simulator.beeswarm.mob are named '"
                        + name + "'. The monolith's map put dropped the second without an error, and "
                        + "the two would then share the map's 'enemy-mob/" + name + "' spawn point.");
            }
            if (mob.isBedrockModelled() && mob.getTexturePath() != null) {
                throw new IllegalStateException("Mob '" + name + "' in simulator.beeswarm.mob "
                        + "declares both a modelPath and a texturePath. The monolith's class: "
                        + "property made those mutually exclusive - one picked a Bedrock model "
                        + "path, the other a texture - and a mob rendering both has no defined "
                        + "appearance.");
            }
            if (!mob.isBedrockModelled() && mob.getTexturePath() == null) {
                throw new IllegalStateException("Mob '" + name + "' in simulator.beeswarm.mob "
                        + "declares neither a modelPath nor a texturePath. The monolith's class: "
                        + "property always resolved to one of the two, and the entity's NBT write "
                        + "had a branch for each; this one has no renderable form.");
            }
        }
    }

    /** How many of the nine are bosses, which is what {@link MobType#BOSS} is for. */
    public long countBosses() {
        return this.mobs.stream().filter(mob -> mob.getType() == MobType.BOSS).count();
    }

    /**
     * A fresh mutable list, for the roster the entity wave will hold per player.
     *
     * <p>{@code mobs} is {@link Collections#emptyList()} by default so a bean that was never bound
     * cannot be mutated; this is the seam that hands a caller something it may add to without
     * changing what every other reader of the config sees.
     */
    public List<EnemyMob> newRoster() {
        List<EnemyMob> roster = new ArrayList<>(this.mobs.size());
        for (BssEnemyMobDefinition definition : this.mobs) {
            roster.add(EnemyMob.from(definition));
        }
        return roster;
    }

}
