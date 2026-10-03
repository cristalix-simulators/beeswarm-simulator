package dev.matswuuu.simulator.beeswarm.entity.mob.enemy;

import dev.matswuuu.simulator.beeswarm.entity.mob.AbstractMob;
import dev.matswuuu.simulator.beeswarm.entity.mob.MobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

/**
 * One of the nine enemy mobs the monolith declared, exactly as {@code configs/mob.yml} declares it.
 *
 * <p><b>This is the config half of {@code EnemyMob}, and it is separate because Jackson cannot reach
 * a builder here.</b> The monolith deserialized a mob through Lombok's {@code @Jacksonized
 * @SuperBuilder}, which is what let {@code EnemyMobBuilder} carry a {@code respawnCooldown(int)}
 * that multiplied by 1000 and a {@code maxHealth(int)} that scaled by level. {@code @Jacksonized}
 * emits a {@code com.fasterxml.jackson.databind.annotation.JsonDeserialize}, which {@code AGENTS.md}
 * forbids and which Jackson 3 does not read, so this port binds a plain bean and
 * {@link EnemyMob#from(BssEnemyMobDefinition)} does the two derived numbers in Java. The arithmetic
 * is the monolith's; the trigger moved from "a setter the builder happened to expose" to a factory.
 *
 * <h2>Three fields are boxed, and one of them has to be</h2>
 *
 * <p>{@code maxHealth} cannot be a primitive: {@code baby}-style entries with an absent key and
 * entries with an explicit {@code 0} would be indistinguishable, and {@code snail} carries
 * {@code maxHealth: 2000000000}, whose level-6 product {@code 2000000000 * 3.6} overflows
 * {@code int}. It is bound as a {@link Long} and {@link EnemyMob} narrows it, so the overflow is
 * visible in this file's test rather than in the arithmetic. {@code level} and {@code damage} are
 * boxed {@code Integer} for the same "absent key versus zero" reason with the opposite payoff: an
 * absent {@code level} would otherwise read as level 1 and scale health by {@code basicMaxHealth},
 * and an absent {@code damage} as 0, which is a mob that cannot be hurt.
 *
 * <h2>What is dropped, and why, in one place</h2>
 *
 * <p>Three of the monolith's keys are not here, and none of them is dropped silently — the shipped
 * {@code configs/mob.yml} does not carry them either, so there is no Jackson unknown-property
 * quiet drop to worry about:
 *
 * <ul>
 *   <li>{@code class:} — the monolith's {@code Class.forName} over
 *       {@code TexturedEnemyEntity} / {@code BedrockEnemyEntity}, which picked a subclass per entry
 *       so the NBT could carry a Bedrock model path or a texture path. Those classes are the mob
 *       entity wave, and the information {@code class:} actually selected is carried instead by
 *       {@link #getModelPath()} and {@link #getTexturePath()}. A dead FQCN in a shipped config is
 *       worse than neither key: it reads as a reference to something that exists.</li>
 *   <li>{@code reward:} — the largest block in all nine files (the scorpion alone lists a hundred
 *       modifier rolls). It is {@code List<AbstractReward>}: {@code BATTLE_POINTS} leaderboard
 *       writes, item drops with {@code min}/{@code max}/{@code probability}, and
 *       {@code item-modifier} rolls with a per-rarity weight table. The payout side is
 *       {@code UserAttackEnemyMobEvent} → {@code UserDefeatEnemyMobEvent} → listeners, none of
 *       which is ported, and nothing in this slice reads a reward. Binding the table without its
 *       consumer is the stub {@code BssBeeType} avoided when it dropped {@code passives:}.</li>
 *   <li>{@code honeyReward:} — declared by exactly one mob ({@code scorpion}, {@code 1000}) and
 *       read by nothing in the monolith this port could find; grepping {@code e08774ee} for
 *       {@code honeyReward} returns the key in {@code scorpion.yml} and nothing else.</li>
 * </ul>
 *
 * <h2>{@link #getBoundingBox()} is six numbers nobody reads yet, and that is deliberate</h2>
 *
 * <p>It is the NMS {@code AxisAlignedBB} the entity needs for {@code setSize}, written as
 * {@code [minX, minY, minZ, maxX, maxY, maxZ]}. Carrying it here rather than re-deriving it from
 * {@link #getWidth()} and {@link #getHeight()} is the point: the monolith's box and its size
 * attributes disagree on purpose ({@code snail} has a box five blocks tall and a height attribute
 * of 2.3), so a reconstruction would invent a geometry nobody wrote.
 *
 * @see EnemyMobConfiguration for the catalogue
 */
@Data
public class BssEnemyMobDefinition {

    /**
     * The stored name, format suffix included. Six of the nine carry a trailing {@code %1}; see
     * {@link AbstractMob#getOriginalName()}.
     */
    @NotBlank
    private String name;

    /**
     * {@link MobType#ENEMY} unless the entry says otherwise — the monolith's
     * {@code EnemyMobBuilder} constructor wrote {@code type(MobType.ENEMY)}, so an entry with no
     * {@code type:} is an enemy and not {@link MobType#UNKNOWN}. Only {@code cavebear},
     * {@code kingbeetle} and {@code stumpsnail} declare {@code BOSS}.
     */
    private MobType type = MobType.ENEMY;

    /** {@link AbstractMob#ARMOR_STAND_ENTITY_TYPE_ID} unless the entry says otherwise. */
    private int entityTypeId = AbstractMob.ARMOR_STAND_ENTITY_TYPE_ID;

    /** A bee must be at least this level to damage the mob; see {@link EnemyMob#canBeBeatenBy}. */
    @NotNull
    private Integer level;

    /**
     * The health before level scaling, i.e. the monolith's {@code basicMaxHealth}.
     *
     * <p>{@link Long} rather than {@code int} because {@code snail} declares {@code 2000000000}
     * and the definition should hold the number its file declares. What
     * {@link EnemyMob#setLevel(int)} then does with it is a narrowing double-to-int cast, which in
     * Java <b>saturates</b> rather than wrapping — so that mob's scaled health is
     * {@link Integer#MAX_VALUE}, not a negative number. See {@link EnemyMob}'s class comment.
     */
    @NotNull
    @PositiveOrZero
    private Long maxHealth;

    /** The mob's attack-damage attribute. */
    @NotNull
    @PositiveOrZero
    private Integer damage;

    /** The mob's movement-speed attribute. */
    private double speed;

    /** The entity's width attribute, which is <b>not</b> the bounding box's width. */
    private float width;

    /** The entity's height attribute, which is <b>not</b> the bounding box's height. */
    private float height;

    /**
     * The render scale. {@code 1} by default, exactly the monolith's {@code @Builder.Default double
     * scale = 1}. Only three entries declare one: {@code kingbeetle} 1.4, and {@code ladybug},
     * {@code mantis}, {@code rhino_beetle} and {@code scorpion} 1.5 — plus {@code stumpsnail} at 5.
     */
    private double scale = 1D;

    /**
     * Seconds before the mob respawns, before the player's {@code MOB_RESPAWN_TIME} and
     * {@code fast-mob-respawn-perk} shorten it. {@link EnemyMob} turns it into milliseconds, which
     * is what the monolith's builder did with a {@code * 1_000}.
     */
    @NotNull
    @PositiveOrZero
    private Integer respawnCooldown;

    /**
     * Whether the mob keeps the damage it took when it despawns and respawns.
     *
     * <p>Only {@code stumpsnail} declares it, and the value is the point: it is the one mob with
     * {@code maxHealth: 2000000000}, so it is a fight that takes hours and a respawn would throw it
     * away. {@link EnemyMob#restore()} reads it.
     */
    private boolean saveHealth;

    /** The Bedrock model the client renders, for the {@code BedrockEnemyEntity} entries. */
    private String modelPath;

    /** The resource-pack texture the client renders, for the {@code TexturedEnemyEntity} entries. */
    private String texturePath;

    /**
     * {@code [minX, minY, minZ, maxX, maxY, maxZ]} — the NMS box, which is independent of
     * {@link #getWidth()} and {@link #getHeight()}. See the class comment.
     */
    private double[] boundingBox;

    /**
     * The map bounding box, or the field, whose name this mob respawns in.
     *
* <p><b>Nothing on this platform resolves it, and that is the honest answer to "where do mobs
     * come from".</b> The monolith's {@code BoundingBoxDeserializer} resolved the name to a
     * {@code FieldService} field if one existed and otherwise to a Wada world-objects box, then grew
     * it five blocks taller. Six of the nine name a <em>field</em> —
     * {@code spider}, {@code mushroom}, {@code pineapple}, {@code blueflower}, {@code rose},
     * {@code cactus} — and {@code configs/field.yml} now declares all sixteen of the monolith's
     * fields, so every one of those six names resolves by name. <b>That still resolves nothing
     * usable</b>, because the file's header says outright that the geometry is a placeholder: every
     * field is one radius-8 flower layer at y 64 in {@code apiary}, chosen to keep the sixteen from
     * sharing a block, because the shape came from the Wada world-objects registry that does not
     * exist here. So the field lookup would now return the wrong rectangle rather than nothing, and
     * the mobs are not spawned by this platform either way. The remaining three name
     * {@code cavebear}, {@code kingbeetle} and {@code stumpsnail}, which are boxes rather than fields
     * and so resolve through nothing at all.
     */
    private String spawnArea;

    /**
     * Whether this mob is a Bedrock-model one.
     *
     * <p>The portable half of the monolith's {@code class:} discriminator, and what the NBT write
     * actually branched on: {@code nbt.setString("bedrockModel2", modelPath)} for a model against
     * {@code nbt.setString(NBTKey.TEXTURE, texturePath)} for a texture. One method rather than an
     * interface, because the two properties are on one bean here where the monolith had them on two
     * subclasses.
     */
    public boolean isBedrockModelled() {
        return this.modelPath != null && !this.modelPath.isBlank();
    }

}
