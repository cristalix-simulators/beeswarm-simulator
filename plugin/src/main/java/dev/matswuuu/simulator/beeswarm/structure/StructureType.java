package dev.matswuuu.simulator.beeswarm.structure;

/**
 * The six kinds of structure the monolith declared, and the discriminator its
 * {@code Class.forName(jsonObject.get("class"))} was doing by hand.
 *
 * <p><b>The monolith had a class per structure for one reason: reflection.</b> {@code StructureConfiguration}
 * read a {@code class:} string out of YAML and instantiated whatever it named, so
 * {@code AntAccessor}, {@code Blender}, {@code Booster}, {@code Dispenser}, {@code InstantConverter}
 * and {@code SproutSummonerStructure} were six near-empty subclasses whose only content was a
 * constructor calling {@code super} with a fixed name, a fixed id prefix and a fixed cooldown. This
 * enum is the same set of names with the reflection removed, which is the platform's convention —
 * {@link dev.matswuuu.simulator.beeswarm.ability.AbilityConfig} argues why a Jackson polymorphic bean
 * was not an option here (it needs {@code @JsonTypeInfo}, whose Jackson 3 annotations live in
 * {@code com.fasterxml}, which {@code AGENTS.md} forbids).
 *
 * <p><b>Two members carry per-kind state and four do not.</b> The booster carries a
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldColor} and the dispenser its
 * {@code items} table, each in a {@link dev.matswuuu.simulator.beeswarm.structure.Structure}
 * subclass with a rule that reads it; the ant accessor, blender, instant converter and sprout
 * summoner are plain instances with a different {@link #getName()}. A <b>rule</b> and
 * <b>state</b> are independent of one another: the sprout summoner is a plain structure whose rule
 * reads no subclass field, and so is the ant accessor — which is why
 * {@link dev.matswuuu.simulator.beeswarm.structure.antaccessor.AntAccessorStructureService} has no
 * guarded cast where {@code BoosterStructureService} and {@code DispenserStructureService} do.
 *
 * <h2>The default cooldowns are the monolith's Java literals, and one is not a literal at all</h2>
 *
 * <p>{@link #defaultCooldownSeconds()} is where five of the six cooldowns lived — they were
 * {@code TimeUnit.MINUTES.toMillis(1)} and friends inside each constructor. The sixth, the dispenser,
 * was the only one the monolith read from config ({@code cooldown: "pt2h"} in {@code dispenser.yml}),
 * so {@link #DISPENSER}'s default is {@link #NO_DEFAULT} and {@code structure.yml} states
 * {@code cooldownSeconds: 7200} on the entry instead. That is the difference carried honestly rather
 * than papered over by inventing a Java literal the monolith did not have.
 *
 * <h2>The answer text is not here, and why</h2>
 *
 * <p>Each monolith constructor also passed an answer string, which was a localized lookup rather
 * than text: {@code I18N.BEESWARM_STRUCTURE_ANSWER_START} ({@code "Начать"}), {@code ..._USE}
 * ({@code "Использовать"}), {@code ..._OPEN} ({@code "Открыть"}) and {@code ..._USE_FOR}, which
 * formatted the ticket name and a count into {@code "Использовать за `%a - %dшт.`"}. All four are
 * Russian, all four were only ever displayed inside a Wada {@code Dialog}, and this project has no
 * i18n layer — {@code AGENTS.md} says user-facing strings are hardcoded literals. Porting the dialog
 * would mean inventing four Russian UI strings and shipping a client this repository does not build;
 * not porting it leaves the strings with no reader at all. So the field is gone and the key is
 * recorded here, one line per kind, for the slice that builds a dialog.
 *
 * <p>The NPC nameplate is the same story with a twist worth knowing: the monolith formatted it with
 * {@code I18NPattern.STRUCTURE_NPC_NAME_PATTERN}, which is {@code "beeswarm.npc.%s-npc.localized-name"}.
 * <b>No entry in either of the monolith's two structure localization files matches that key</b> —
 * they hold {@code beeswarm.structure.<name>.npc-name}. The nameplate was therefore already blank
 * upstream, and there is no string to carry here. See
 * {@link dev.matswuuu.simulator.beeswarm.structure.StructureNpcPlacer}.
 */
public enum StructureType {

    /**
     * The monolith's {@code AntAccessor}: one minute, {@code beeswarm.structure.answer.start}.
     *
     * <p><b>Its press rule is ported and its item exists; what is still missing is the ants.</b>
     * {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService} runs the challenge —
     * the rounds, the once-a-second sweep, the pollen progress and the reward band — and
     * {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengePollenListener} is the fourth
     * listener on {@code PollenManager}'s composed consumer. That is what closed Task 37's refusal of
     * this kind, which said {@code challenge/ant/} "does not exist here".
     *
     * <p>The second half came with this slice. {@code ant-pass} was a monolith {@code item.base.other}
     * inventory entry rather than a {@code GameObject}, which is what the dispenser's shipped table
     * had refused for since Task 53 and what kept {@code BssShopTest}'s fixture row
     * {@code NOT_REGISTERED}; it is now {@link dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem}
     * on {@code simulator.beeswarm.item.base.other}, and
     * {@link dev.matswuuu.simulator.beeswarm.structure.antaccessor.AntAccessorStructureService} is
     * the registered rule that spends one and starts a challenge.
     *
     * <p><b>What a ported rule does <em>not</em> fix is the round itself:</b> a round opens with no ants
     * in it until the ant entity family lands, so a challenge started today scores zero and takes its
     * lowest reward band. That half is stated in
     * {@link dev.matswuuu.simulator.beeswarm.structure.StructureService#missingRule(StructureType)},
     * which for a ported kind now reads as a <em>wiring bug</em> — the string is only ever consulted
     * when no rule was found at all.
     */
    ANT_ACCESSOR("ant-accessor", 60L),

    /**
     * The monolith's {@code Blender}: three seconds, {@code beeswarm.structure.answer.open}.
     * Its press path opened a client screen on a {@code bss:blender-*} channel and nothing else, so
     * there is no server-side rule to port — see {@link dev.matswuuu.simulator.beeswarm.structure.StructureService}.
     */
    BLENDER("blender", 3L),

    /**
     * The monolith's {@code Booster}: one hour, {@code beeswarm.structure.answer.use}.
     *
     * <p>See {@link dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructureService}.
     */
    BOOSTER("booster", 3600L),

    /**
     * The monolith's {@code Dispenser}: its cooldown came from config, so there is no default.
     *
     * <p><b>Its press rule is ported and its shipped table pays.</b> Task 37 refused it by name with the
     * words *"the reward system … {@code dev.matswuuu.beeswarm.reward.RewardService} does not exist
     * here"*, which was wrong: the reward system is the platform's
     * {@link dev.matswuuu.simulator.reward.RewardService}, built by {@code SimulatorModule.preInit()}
     * with its own {@code GameObjectRewardHandler}. See
     * {@link dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructureService}.
     *
     * <p>The second half of that refusal — the shipped table's {@code ant-pass} being no
     * {@code GameObject} — closed with {@code simulator.beeswarm.item.base.other}, so a press of the
     * shipped {@code ant-pass-dispenser} hands out a pass and answers
     * {@link dev.matswuuu.simulator.beeswarm.structure.StructureService.Outcome#ACTIVATED}. A table
     * naming anything else still answers {@code NO_REWARD}; see {@code NO_REWARD}'s own javadoc.
     */
    DISPENSER("dispenser", Long.MIN_VALUE),

    /**
     * The monolith's {@code InstantConverter}: fifteen minutes, and the only answer built rather than
     * referenced ({@code ..._USE_FOR} with the ticket name and a count of one). Its press rule
     * spent a ticket and converted the pollen bank; the conversion exists in this repository but
     * privately, in the micro-converter item's handler — see {@link dev.matswuuu.simulator.beeswarm.structure.StructureService}.
     */
    INSTANT_CONVERTER("instant-converter", 900L),

    /**
     * The monolith's {@code SproutSummonerStructure}: four hours,
     * {@code beeswarm.structure.answer.use}.
     *
     * <p><b>Its press rule is ported.</b> Task 37 refused it by name because
     * {@code SproutService} did not exist on this platform; both of that refusal's causes are gone —
     * {@code field/} was unfrozen and the reward system landed — and
     * {@link dev.matswuuu.simulator.beeswarm.structure.sproutsummoner.SproutSummonerStructureService}
     * draws one of five non-common kinds over {@code FieldService.getRandomField} and spawns it.
     *
     * <p>What a sprout still has no geometry for is its block construction: the monolith copied it
     * from a Wada {@code uniqueBoundingBoxes} registry that this platform does not have, which is
     * the same absent geometry {@code configs/field.yml}'s header records for the sixteen fields.
     * That costs the client the blocks to draw, and nothing the server does.
     */
    SPROUT_SUMMONER("sprout-summoner", 14400L);

    /**
     * "This kind never had a default cooldown; the config must state one."
     *
     * <p>A {@code long} cannot carry it, so the constant is {@link Long#MIN_VALUE} and
     * {@link #defaultCooldownSeconds()} returns a nullable {@link Long} rather than a primitive.
     * {@code DISPENSER} is the only member that uses it, and {@code -1} would have been a legal
     * cooldown. It cannot be the enum constant's own argument either - a forward reference - so the
     * literal appears twice and {@link #defaultCooldownSeconds()} is what compares them.
     */
    public static final long NO_DEFAULT = Long.MIN_VALUE;

    /**
     * The monolith's {@code Structure.name}: the family key, which every member of a family shares.
     *
     * <p>It is the value the monolith hardcoded into each {@code super(...)} call and is <b>not</b>
     * read from YAML — all ten of the monolith's structure entries declared a {@code name:}
     * key and every one of them was ignored, because no structure constructor took one and the
     * monolith's object mapper ignored unknown properties. Deriving it from the type makes the dead
     * key impossible to carry by accident.
     */
    private final String name;

    private final long defaultCooldownSeconds;

    StructureType(String name, long defaultCooldownSeconds) {
        this.name = name;
        this.defaultCooldownSeconds = defaultCooldownSeconds;
    }

    /** The monolith's family key. See {@link #name}. */
    public String getName() {
        return name;
    }

    /**
     * The cooldown a config entry gets when it states none, in seconds, or {@code null} for a kind
     * that always had to be configured. {@link dev.matswuuu.simulator.beeswarm.structure.config.StructureDefinition}
     * turns the {@code null} into a naming startup failure rather than a silent zero.
     */
    public Long defaultCooldownSeconds() {
        return this.defaultCooldownSeconds == NO_DEFAULT ? null : this.defaultCooldownSeconds;
    }
}