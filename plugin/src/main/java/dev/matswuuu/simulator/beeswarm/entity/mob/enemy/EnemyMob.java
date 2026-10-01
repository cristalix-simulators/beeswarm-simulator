package dev.matswuuu.simulator.beeswarm.entity.mob.enemy;

import dev.matswuuu.simulator.beeswarm.entity.mob.AbstractMob;
import dev.matswuuu.simulator.beeswarm.entity.mob.MobType;

import java.util.Objects;
import java.util.UUID;

/**
 * One enemy mob, live: its health, whether it is on the map, when it died, and how long it stays
 * dead. The runtime half of what the monolith kept in one {@code @SuperBuilder} bean.
 *
 * <p>Ported from {@code e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/entity/mob/
 * enemy/EnemyMob.java}. What the monolith held in the builder and what it held in mutable fields is
 * split here in the same way {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee} splits the
 * monolith's single {@code Bee} document: the configuration is
 * {@link BssEnemyMobDefinition}, this is what the fight mutates, and nothing here is persisted
 * because nothing persists it yet — see "What is not here".
 *
 * <h2>The health curve, and the one place the monolith computed it twice</h2>
 *
 * <pre>{@code
 *   EnemyMob.setLevel(int level):                       // the runtime setter
 *       this.level  = level;
 *       maxHealth = level > 1 ? (int) (basicMaxHealth * (level * 0.6)) : basicMaxHealth;
 *       health    = maxHealth;
 *
 *   EnemyMobBuilder.level(int level):                   // the config binder
 *       if (maxHealth > 0 && level > 1) { maxHealth = (int) (maxHealth * (level * 0.6)); health = maxHealth; }
 *       this.level = level;
 *
 *   EnemyMobBuilder.maxHealth(int maxHealth):           // the config binder
 *       basicMaxHealth = maxHealth;
 *       if (level > 1) maxHealth = (int) (maxHealth * (level * 0.6));
 *       this.maxHealth = maxHealth; health = maxHealth;
 * }</pre>
 *
 * <p>Two rules for the same number, and the builder's copy is the fragile one: it scales from
 * whatever {@code maxHealth} already holds, which is {@code 0} when {@code level} is bound before
 * {@code maxHealth} — the order all nine monolith files happen to use — so the builder's
 * {@code level(int)} branch is dead and {@code maxHealth(int)} is what actually scales. Neither
 * depends on which key the YAML wrote first, and this port keeps only the setter's rule, called once
 * from {@link #from(BssEnemyMobDefinition)} after {@code basicMaxHealth} is set. The result is
 * identical for every shipped definition and no longer has a file-order dependency.
 *
 * <p>The scaling is {@code (int)} on a {@code double}, so it truncates — and <b>in binary floating
 * point, not in decimal</b>, which is observable exactly once in the shipped catalogue.
 * {@code 12 * 0.6} is {@code 7.199999999999999}, so {@code (int) (1800 * that)} is
 * <b>{@code 12959}</b> rather than the 12960 the decimal arithmetic suggests. The other five
 * products that take the branch are exact — {@code spider} 144, {@code mantis} 396, {@code scorpion}
 * 660, {@code kingbeetle} 3600, {@code werewolf} 630 — because {@code 4 * 0.6},
 * {@code 5 * 0.6}, {@code 7 * 0.6} and {@code 10 * 0.6} are all exactly representable, while
 * {@code 6 * 0.6} is not. So {@code cavebear} is the only shipped mob whose health is not the number
 * a reader would compute, and it is one health point.
 * {@code EnemyMobTest.healthIsTheTruncatedLevelScaledValue} pins all nine.
 *
 * <p>{@code level <= 1} skips the multiplication entirely rather than multiplying by a number at or
 * below 0.6, which is why the three level-1 mobs are not 35% of themselves.
 *
 * <h2>{@code stumpsnail} saturates, and it is the only one that can</h2>
 *
 * <p>{@code snail.yml} declares {@code maxHealth: 2000000000} at level 6, so the product
 * {@code 2000000000 * 3.6 = 7.2e9} is past {@link Integer#MAX_VALUE}. The narrowing conversion from
 * {@code double} to {@code int} in Java <b>saturates</b> — it does not wrap, which is the wrong
 * intuition from C and from {@code int} overflow — so this mob's scaled health is exactly
 * {@link Integer#MAX_VALUE} and its health bar reads at maximum rather than below zero. That is
 * also what the monolith got, since it is the same cast in the same language, so there is no
 * divergence to reconcile; the reason it is written down is that {@code BssEnemyMobDefinition}
 * binds a {@link Long} and a reader deserves to know that the {@code Long} is not honoured all the
 * way through.
 *
 * <h2>{@code respawnCooldown} is in milliseconds from construction</h2>
 *
 * <p>The monolith's {@code EnemyMobBuilder.respawnCooldown(int)} wrote {@code respawnCooldown *
 * 1_000} and the config files are in seconds — {@code 600}, {@code 43200}, {@code 57600}. A
 * constructor that takes millis and a definition that holds seconds keeps the unit change in one
 * visible {@code from}, and {@link #getRespawnCooldown()} therefore hands out what
 * {@link dev.matswuuu.simulator.beeswarm.entity.mob.EnemyMobService} compares against
 * {@code System.currentTimeMillis()} without a second conversion anywhere.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li><b>The entity.</b> {@code createEntity(Location, UUID)} and the {@code getHealth} →
 *       {@code entity.setHealth} write belong to the mob-entity wave; see {@link AbstractMob}'s
 *       "What is not here". {@link #setHealth(int)} is therefore the field write only, which is the
 *       half every reader of this class actually wants.</li>
 *   <li><b>{@code reward}.</b> Nine hundred lines of reward table with no ported consumer; see
 *       {@link BssEnemyMobDefinition}'s drop list.</li>
 *   <li><b>{@code getTexture()} and {@code getTextureLocation()}.</b> Both answer with an
 *       {@code ItemStack} of a profile skull, which is {@code ru.cristalix.core:bukkit-api} and a
 *       client-menu concern; the {@code mod} module is a stub and nothing builds a mob menu.</li>
 *   <li><b>Persistence.</b> The monolith held one {@code EnemyMob} per player in
 *       {@code User.mobs}, so a mob's {@code health}/{@code deathTime}/{@code alive} survived a
 *       relogin — that is what makes {@code saveHealth} mean anything across sessions. There is no
 *       mob roster on {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer} and none is
 *       added here, so every mob this slice builds is rebuilt from its definition with full health
 *       the first time it is asked for. That is the honest current state and it is why nothing
 *       calls {@link #restore()} either.</li>
 * </ul>
 */
public class EnemyMob extends AbstractMob {

    /**
     * The level-scaling multiplier, verbatim: {@code level * 0.6}.
     *
     * <p>Not {@code 0.6} in isolation, because the product is {@code level * 0.6} and not
     * {@code level} scaled by a rate — the two agree only for level 1, which skips the branch.
     */
    public static final double LEVEL_SCALE = 0.6;

    /** What a bee at a given level deals before any stat multiplies it. See {@link #canBeBeatenBy}. */
    private final int damage;

    /** Milliseconds, already converted from the definition's seconds. See the class comment. */
    private final long respawnCooldown;

    /** The health this mob has at level 1 — the definition's {@code maxHealth}, unnested. */
    private int basicMaxHealth;

    /** Whether {@link #restore()} leaves a wounded mob wounded. Only {@code stumpsnail} says yes. */
    private final boolean saveHealth;

    /** The render scale. Carried and read by nothing; see {@link BssEnemyMobDefinition#getScale()}. */
    private final double scale;

    private int level;
    private int maxHealth;
    private int health;

    /** When this mob died, in epoch millis, or {@code 0} while it has never died. */
    private long deathTime;

    /** Whether this mob is currently in the world. The monolith's field of the same name. */
    private boolean alive;

    private EnemyMob(UUID uuid, String name, MobType type, int entityTypeId,
                      double speed, float width, float height,
                      int damage, long respawnCooldown, int basicMaxHealth,
                      boolean saveHealth, double scale) {
        super(uuid, name, type, entityTypeId, speed, width, height);
        this.damage = damage;
        this.respawnCooldown = respawnCooldown;
        this.basicMaxHealth = basicMaxHealth;
        this.saveHealth = saveHealth;
        this.scale = scale;
    }

    /**
     * The monolith's {@code EnemyMobBuilder}, as a factory: everything the two builder overrides did
     * — {@code respawnCooldown * 1_000} and the level-scaled {@code maxHealth} — happens here, in
     * one place, in an order that does not depend on the YAML's key order.
     *
     * <p>The uuid is random per call, matching {@code @Builder.Default UUID.randomUUID()}. Two mobs
     * from one definition are therefore two mobs; {@link EnemyMobConfiguration} hands each player
     * its own set when the roster arrives.
     */
    public static EnemyMob from(BssEnemyMobDefinition definition) {
        Objects.requireNonNull(definition, "definition");
        // @JsonProperty-backed fields are boxed so an absent key is not a zero; see the definition.
        Integer level = Objects.requireNonNull(definition.getLevel(),
                definition.getName() + " declares no level");
        Long maxHealth = Objects.requireNonNull(definition.getMaxHealth(),
                definition.getName() + " declares no maxHealth");
        Integer respawnCooldown = Objects.requireNonNull(definition.getRespawnCooldown(),
                definition.getName() + " declares no respawnCooldown");
        Integer damage = Objects.requireNonNull(definition.getDamage(),
                definition.getName() + " declares no damage");

        EnemyMob mob = new EnemyMob(
                UUID.randomUUID(),
                definition.getName(),
                definition.getType(),
                definition.getEntityTypeId(),
                definition.getSpeed(),
                definition.getWidth(),
                definition.getHeight(),
                damage,
                respawnCooldown * 1000L,
                maxHealth.intValue(),
                definition.isSaveHealth(),
                definition.getScale());
        mob.setLevel(level);
        return mob;
    }

    /**
     * Sets the level and re-derives both health numbers from {@link #basicMaxHealth}. The monolith's
     * {@code EnemyMobBuilder.level(int)} left an already-set {@code maxHealth} alone once scaled, so
     * calling this twice does not compound — it recomputes from the definition's own number.
     *
     * <p>The ant challenge is the one caller in the monolith ({@code ant.setLevel(round / 3 + 1)})
     * and it is not ported, so this exists to be called by the wave that scales a mob to a player.
     */
    public void setLevel(int level) {
        this.level = level;
        this.maxHealth = level > 1 ? (int) (this.basicMaxHealth * (level * LEVEL_SCALE)) : this.basicMaxHealth;
        this.health = this.maxHealth;
    }

    /**
     * Sets the health, and writes it to the entity when there is one.
     *
     * <p>The entity write is absent with the entity; see "What is not here". The field write is not
     * absent, because it is what {@link #getHealth()} hands the attack handler and the defeat path.
     */
    public void setHealth(int health) {
        this.health = health;
    }

    /**
     * The monolith's {@code restore()}, called when this mob dies or leaves its area: clear the
     * death clock, mark it not-alive, and refill it — <b>unless</b> {@code saveHealth}, which is how
     * {@code stumpsnail}'s two-billion health survives a respawn.
     */
    public void restore() {
        this.deathTime = 0;
        this.alive = false;
        if (!this.saveHealth) {
            this.health = this.maxHealth;
        }
    }

    /**
     * Whether a bee at {@code beeLevel} is allowed to land a hit at all.
     *
     * <p>The monolith's {@code attack} compared levels before it computed damage and sent a zero
     * hit packet when the bee was the weaker one. Keeping the comparison here rather than in the
     * handler means the rule is a property of the mob and is testable without a bee: a level-12
     * {@code cavebear} cannot be touched by a level-11 bee at all, whatever the attack stat says.
     */
    public boolean canBeBeatenBy(int beeLevel) {
        return beeLevel >= this.level;
    }

    public int getDamage() {
        return this.damage;
    }

    /** Milliseconds. Compare against {@code System.currentTimeMillis() - deathTime}. */
    public long getRespawnCooldown() {
        return this.respawnCooldown;
    }

    public int getBasicMaxHealth() {
        return this.basicMaxHealth;
    }

    public boolean isSaveHealth() {
        return this.saveHealth;
    }

    public double getScale() {
        return this.scale;
    }

    public int getLevel() {
        return this.level;
    }

    public int getMaxHealth() {
        return this.maxHealth;
    }

    public int getHealth() {
        return this.health;
    }

    public long getDeathTime() {
        return this.deathTime;
    }

    public void setDeathTime(long deathTime) {
        this.deathTime = deathTime;
    }

    public boolean isAlive() {
        return this.alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

}
