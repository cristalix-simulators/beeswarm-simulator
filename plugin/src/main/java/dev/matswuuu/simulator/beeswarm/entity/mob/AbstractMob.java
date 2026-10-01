package dev.matswuuu.simulator.beeswarm.entity.mob;

import java.util.UUID;

/**
 * Everything a {@link AbstractMob} knows that is not a number the combat rules read: its identity,
 * its name, and the three attributes the client renders behind.
 *
 * <h2>The name is stored <em>with</em> the {@code %1}, and stripping is a read</h2>
 *
 * <p>The monolith's {@code getName()} is
 * <pre>{@code   return name.contains("%") ? name.substring(0, name.length() - 2) : name; }</pre>
 * and six of the nine shipped enemy definitions store a name carrying a trailing format specifier:
 * {@code spider%1}, {@code ladybug%1}, {@code mantis%1}, {@code rhino_beetle%1},
 * {@code scorpion%1}, {@code werewolf%1}. The suffix is <b>load-bearing</b>: the monolith looked a
 * mob's spawn point up by {@link #getOriginalName()} — the suffixed string — and the map's point is
 * literally named {@code spider%1}. So the raw name is the identity and the stripped name is only
 * the human label, which is why {@link #getOriginalName()} exists and {@link #getName()} does not
 * mutate.
 *
 * <p>The strip is {@code length() - 2} rather than {@code lastIndexOf('%')}, and that is the
 * monolith's literal: it removes two characters on the strength of the name containing a
 * {@code %} <em>anywhere</em>. Every one of the nine names ends in {@code %1}, so both readings
 * agree on the shipped catalogue and differ only on a name a future definition could carry. Keep
 * the literal; do not quietly replace it with a suffix parse without deciding what a name without a
 * two-character suffix should render as.
 *
 * <h2>The uuid is a constant of the mob, not of a spawn</h2>
 *
 * <p>The monolith's {@code @Builder.Default UUID uuid = UUID.randomUUID();} ran once per
 * deserialization, so a mob held on a player kept the same uuid for as long as that player held it.
 * Here it is a constructor argument for the same reason: two mobs built from one definition must
 * not be the same entity, and a mob rebuilt on a {@code /sim reload} must not become a new one.
 *
 * <h2>What is not here, and it is not a gap in the port — it is the mob-entity wave</h2>
 *
 * <p>Three members of the monolith's {@code AbstractMob} are absent, and all three are the same
 * omission:
 *
 * <ul>
 *   <li>{@code spawnEntity(Location)}, which wrote an NBT entity id and called
 *       {@code world.addEntity(entity, SpawnReason.CUSTOM)};</li>
 *   <li>{@code getLocation()}, which answered {@code null} for an unspawned mob and otherwise a
 *       {@code new Location(...)} from three NMS doubles;</li>
 *   <li>the {@code T entity} field they share, a {@code net.minecraft.server.v1_12_R1.EntityMonster}
 *       subclass with custom NBT, a goal selector and a bounding box.</li>
 * </ul>
 *
 * <p>Declaring them would mean either an accessor that can only ever answer {@code null} or a
 * parameter typed {@code Object} that throws — one of the two shapes this project has spent
 * twelve slices refusing, because both are silent to the compiler and to a green suite. So the
 * accessors are not declared at all, and the wave that writes {@code EntityEnemyMob} adds them
 * together with the NMS class they read. {@link dev.matswuuu.simulator.beeswarm.bee.handler.BeeAttackHandler}
 * is the one thing in this repository that would call {@code getLocation()}, and it is the reason
 * the mob-entity wave and the attack handler's server half are the same piece of work.
 *
 * @see EnemyMob for the combat half
 * @see MobType for the three kinds and where the {@code ENEMY} default comes from
 */
public abstract class AbstractMob {

    /**
     * {@code EntityType.ARMOR_STAND.typeId} on this platform.
     *
     * <p>Not read from {@code EntityType}: that class is in {@code ru.cristalix.core:bukkit-api},
     * which {@code AGENTS.md} keeps off this module's test classpath, and a constant initialiser
     * that touches it turns every test loading a mob into a {@code NoClassDefFoundError} instead of
     * an assertion.
     *
     * <p>Verified in the resolved {@code gg.cristalix:diamondpaper} jar on the compile classpath,
     * where {@code EntityType}'s static initialiser builds {@code ARMOR_STAND} with
     * {@code bipush 30} — {@code javap -c} on {@code org/bukkit/entity/EntityType.class}.
     *
     * <p>It is the right default here because the monolith's was: a mob with no
     * {@code entityTypeId} renders as an armour stand carrying the client-side model, and six of
     * the nine shipped definitions declare no id (only {@code spider}, {@code cavebear} and
     * {@code werewolf} do).
     */
    public static final int ARMOR_STAND_ENTITY_TYPE_ID = 30;

    /** What a mob is when its class does not say. {@link MobType#UNKNOWN}; see {@link MobType}. */
    public static final MobType DEFAULT_TYPE = MobType.UNKNOWN;

    private final UUID uuid;
    private final String name;
    private final MobType type;
    private final int entityTypeId;

    private final double speed;
    private final float width;
    private final float height;

    /**
     * @param uuid         the mob's identity, stable across rebuilds
     * @param name         the stored name, suffix included — see the class comment
     * @param type         {@code null} means {@link #DEFAULT_TYPE}
     * @param entityTypeId the NMS id the client renders behind, or {@link #ARMOR_STAND_ENTITY_TYPE_ID}
     * @param speed        the movement-speed attribute
     * @param width        the entity's width attribute
     * @param height       the entity's height attribute
     */
    protected AbstractMob(UUID uuid, String name, MobType type, int entityTypeId,
                          double speed, float width, float height) {
        this.uuid = uuid;
        this.name = name;
        this.type = type == null ? DEFAULT_TYPE : type;
        this.entityTypeId = entityTypeId;
        this.speed = speed;
        this.width = width;
        this.height = height;
    }

    /** The stored name, {@code %1} suffix and all. The identity a map's spawn point is keyed by. */
    public String getOriginalName() {
        return this.name;
    }

    /** The display name: the stored name with a two-character format suffix removed. */
    public String getName() {
        return this.name.contains("%") ? this.name.substring(0, this.name.length() - 2) : this.name;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public MobType getType() {
        return this.type;
    }

    public int getEntityTypeId() {
        return this.entityTypeId;
    }

    public double getSpeed() {
        return this.speed;
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

}
