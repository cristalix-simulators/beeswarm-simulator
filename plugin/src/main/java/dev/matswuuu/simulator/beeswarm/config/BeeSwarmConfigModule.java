package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.config.provider.ConfigProvider;
import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.AbilityService.AbilityKindConfig;
import dev.matswuuu.simulator.beeswarm.ability.beamstorm.BeamStormConfig;
import dev.matswuuu.simulator.beeswarm.ability.bearmorph.BearMorphConfig;
import dev.matswuuu.simulator.beeswarm.ability.bomb.BombConfig;
import dev.matswuuu.simulator.beeswarm.ability.boost.BoostAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.easterbunny.EasterBunnyConfig;
import dev.matswuuu.simulator.beeswarm.ability.flowertsunami.FlowerTsunamiAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.goo.GlobConfig;
import dev.matswuuu.simulator.beeswarm.ability.goo.GumdropBarrageConfig;
import dev.matswuuu.simulator.beeswarm.ability.heartwave.HeartWaveAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.ice.IceBlastAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.mark.MarkConfig;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulAscenderAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulReaperAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.tokenlink.TokenLinkConfig;
import dev.matswuuu.simulator.beeswarm.ability.triangulate.TriangulationAbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.vicious.ImpaleConfig;
import dev.matswuuu.simulator.beeswarm.ability.vicious.ShootingSpikeConfig;
import dev.matswuuu.simulator.beeswarm.ability.water.WaterAbilityConfig;
import dev.matswuuu.simulator.beeswarm.badge.BssBadgeConfig;
import dev.matswuuu.simulator.beeswarm.bubble.BubbleConfiguration;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeFeedConfig;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.celebration.configuration.EasterCelebrationConfiguration;
import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMobConfiguration;
import dev.matswuuu.simulator.beeswarm.field.FieldConfig;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.flame.FlameConfiguration;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.DraughtPhenomenon;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.PhenomenonConfiguration;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.RainPhenomenon;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.SnowPhenomenon;
import dev.matswuuu.simulator.beeswarm.structure.config.StructureConfig;
import dev.matswuuu.simulator.beeswarm.item.config.BssAmuletConfig;
import dev.matswuuu.simulator.beeswarm.item.config.BssArmorConfig;
import dev.matswuuu.simulator.beeswarm.item.config.BssItemConfig;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.config.BssSprinklerConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.config.BssEggConfig;
import dev.matswuuu.simulator.beeswarm.item.jelly.config.BssJellyConfig;
import dev.matswuuu.simulator.beeswarm.item.lootbox.config.BssModifierLootboxConfig;
import dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig;
import dev.matswuuu.simulator.beeswarm.item.other.config.BssOtherItemConfig;
import dev.matswuuu.simulator.beeswarm.item.treat.config.BssTreatConfig;
import dev.matswuuu.simulator.beeswarm.item.special.config.BssSpecialItemConfig;
import dev.matswuuu.simulator.config.ConfigModule;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Getter
public class BeeSwarmConfigModule extends ConfigModule {

    /**
     * The prefix every ability kind sits under. Eighteen of them, one per kind; see
     * {@link AbilityConfig} for why there is not one.
     *
     * <p>Thirteen of the eighteen are the prefix {@code tools/migrate-configs} had already
     * reserved for the corresponding monolith file, verbatim; the other five are the split of
     * the bare {@code simulator.beeswarm.ability} it had to use for {@code bearMorph.yml},
     * {@code bomb.yml}, {@code boost.yml} and {@code vicious.yml} because all four declared the
     * same {@code hive.bee.abilities} key. (The four files are five prefixes: {@code vicious.yml}
     * declares both {@code impale} and {@code shooting-spike}.)
     */
    private static final String ABILITY_PREFIX = "simulator.beeswarm.ability.";

    private static final PathMatcher ROOT_MATCHER =
            FileSystems.getDefault().getPathMatcher("glob:**/*");

    private ConfigSupplier<FieldConfig> fieldConfig;

    /**
     * The tool catalogue, on the prefix {@code tools/migrate-configs} had already reserved for
     * the monolith's {@code item/equipable/tool/tool.yml} ({@code item.shopItem.tool}). Using that
     * exact string rather than a shorter one is a choice: {@code simulator.beeswarm.item} is
     * already reserved for the monolith's {@code beeswarm.item.limit} caps, and binding a bean at
     * the parent of a path another bean binds would have the two overwrite each other's subtree on
     * every reload. The cost is a {@code ...tool.tools} key in the YAML, which is honest about
     * what the file holds.
     */
    private ConfigSupplier<BssItemConfig> itemConfig;

    /**
     * The armour catalogue, on {@code simulator.beeswarm.item.shopItem.armor} — the prefix the
     * migration tool reserved for {@code beeswarm/item/equipable/armor/*.yml}, minus the
     * {@code bag} segment.
     *
     * <p><b>That {@code bag} was a monolith bug, not a scheme.</b> All four of the monolith's
     * armour files — {@code hat.yml}, {@code bag.yml}, {@code belt.yml} and {@code boots.yml} —
     * declared {@code item.shopItem.armor.bag.list}, so the merged tree kept whichever bound last
     * and three of the four families were unreachable. The tool inherited the collision
     * faithfully because it reads key paths rather than file names.
     *
     * <p><b>One prefix, and a {@code slot:} per entry, rather than four prefixes.</b> The slot is
     * data for armour — the monolith's {@code ArmorItem} was one class for 34 pieces across four
     * slots — so it cannot be a constant the way {@code BssTool}'s is. Four prefixes would move it
     * into the file layout, which no Java code can see, and would need four suppliers plus an
     * aggregating config. The guarantee four prefixes would buy, that {@code slot} cannot be
     * <em>wrong</em>, comes for free from typing the field as {@code EquipmentSlot}: Jackson
     * resolves {@code HAT} to the constant and anything else is a bind failure at
     * {@code reload()}. {@code configs/armor.yml} has the long form.
     */
    private ConfigSupplier<BssArmorConfig> armorConfig;

    /**
     * The amulet catalogue, on {@code simulator.beeswarm.item.shopItem.amulet} — the third
     * {@code shopItem} family, beside the tool and the armour.
     *
     * <p><b>Not the {@code simulator.beeswarm.amulet} the migration tool reserved.</b> That prefix
     * was reserved for {@code beeswarm/amulet/*.yml}, which is six files: five that declare the
     * catalogue and a sixth — {@code beeswarm/amulet/amulet.yml} — that is an entirely different
     * thing on the same key, holding {@code upgrade-level-period}, {@code upgrade-price-multiplier}
     * and the {@code changeReward} price list. One prefix would name both a 17-entry item catalogue
     * and an upgrade economy, so this one is filed under {@code ...item.shopItem} with its two
     * siblings and the reserved prefix is left for the economy it was really about.
     *
     * <p><b>One prefix for all five catalogue files</b>, which all declared
     * {@code beeswarm.amulet.amulets}: the same collision the armour slice found at
     * {@code item.shopItem.armor.bag.list}, resolved the same way. Five prefixes would have moved
     * the amulet <em>kind</em> — the thing the generation subsystem branches on — out of the data
     * and into the file layout, and needed five suppliers plus an aggregating config, because
     * {@code GameObjectService.registerConfig} takes a single one. {@code configs/amulet.yml} has
     * the long form.
     */
    private ConfigSupplier<BssAmuletConfig> amuletConfig;

    /**
     * The sprinkler catalogue, on {@code simulator.beeswarm.item.shopItem.sprinkler} — the fifth
     * {@code shopItem} sibling, beside the tool, the armour, the amulet and (one prefix over)
     * the special items.
     *
     * <p><b>Nothing collided here and nothing was re-keyed for a reason.</b> The monolith's
     * {@code beeswarm/item/equipable/sprinkler/sprinkler.yml} declared the bare key
     * {@code item.shopItem.sprinkler}, so a name-derived prefix would have been
     * {@code simulator.beeswarm.item.shopItem.sprinkler} anyway — the same string. Unlike the armour
     * (four files on {@code ...armor.bag.list}) and the amulet (five on
     * {@code beeswarm.amulet.amulets}) there is no key collision to fix, and unlike the tools the
     * per-entry {@code type: sprinkler} could be dropped because the prefix already says it.
     *
     * <p><b>The sprinkler is also the first {@code shopItem} prefix that has a consumer beyond the
     * item itself.</b> {@code SPRINKLER_COUNT}, {@code SPRINKLER_RADIUS} and
     * {@code SPRINKLER_RATE} are read every tick by
     * {@link dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService}, so a typo in one of
     * those names would not be a dead tooltip line — it would be a sprinkler that never fires. The
     * three names are in {@link dev.matswuuu.simulator.beeswarm.stat.BeeStatNames#allRequired()},
     * which turns their removal from {@code simulator.stat} into a named boot failure.
     */
    private ConfigSupplier<BssSprinklerConfig> sprinklerConfig;

    /**
     * The special-item catalogue, on {@code simulator.beeswarm.item.special} — the fourth
     * {@code shopItem} sibling, beside the tool, the armour and the amulet.
     *
     * <p><b>One prefix for the monolith's five files.</b> {@code tools/migrate-configs} reserved
     * five — {@code .special.gumdrops}, {@code .special.jellyBeans}, {@code .special.magicBean},
     * {@code .special.microConverter}, {@code .special.nightBell} — one per file, because it derives
     * a target from a key path and each of the five files sat on its own. They are one here because
     * {@code ConfigurationService.registerConfig} binds one class at one prefix, so five prefixes
     * means five beans and five suppliers for a family whose five members differ only in what a use
     * handler does with them.
     *
     * <p><b>And unlike the armour and amulet, these five do not collide.</b> Each sat on its own
     * key ({@code item.special.gumdrops.list} and so on), so there is no key-collision bug being
     * fixed here — the collapse is the platform's one-bean-per-family cost, not a repair. The five
     * <em>names</em> are untouched inside one {@code items} array, and they are what
     * {@code GameObjectService}, the shop's {@code productId} and {@code UseItemPayload.itemName}
     * all address.
     *
     * <p><b>It grants no stat</b>, and that is why it is absent from
     * {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES} — that test fails any listed
     * prefix yielding zero references, so listing this one would be a build failure rather than
     * coverage. See {@code configs/specialItem.yml}'s header.
     */
    private ConfigSupplier<BssSpecialItemConfig> specialItemConfig;

    /**
     * The badge catalogue, on {@code simulator.beeswarm.badge} — the fifth game prefix, and the
     * first one that is not an item catalogue.
     *
     * <p>The prefix is the one {@code tools/migrate-configs} already derived for the monolith's
     * {@code beeswarm/badge.yml}, whose key path is the bare top-level {@code badge} rather than a
     * {@code beeswarm.} path, so the tool's {@code GAME_ROOTS} mapping is used verbatim and no rule
     * override was needed.
     *
     * <p><b>And it is not a {@code GameObjectConfig}.</b> Every other game prefix here hands its
     * bean to {@code gameObjectService.registerConfig}, which is what gives it a name index, a
     * factory and a persisted document. A badge is none of those: nothing grants one, nothing buys
     * one, and its progress is a per-player number rather than an instance. See
     * {@link dev.matswuuu.simulator.beeswarm.badge.BssBadgeConfig}.
     */
    private ConfigSupplier<BssBadgeConfig> badgeConfig;

    /**
     * The bee-type catalogue, on {@code simulator.beeswarm.bee} — the sixth game prefix, and the
     * first whose bean is not about an item at all.
     *
     * <p>{@code tools/migrate-configs} reserved this for the monolith's
     * {@code beeswarm/bee/beeType.yml}, and <b>also</b> for {@code beeswarm/bee/bee.yml}: the tool's
     * {@code document_keys} walks the deepest single-child chain of a document's top-level key, and
     * both files collapse onto {@code beeswarm.bee}. {@code configs/bee.yml} therefore carries the
     * thirty-seven bee types and not the second file's five feeding-and-gifting keys; see that file's
     * header and {@link dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig}.
     *
     * <p>Not a {@code GameObjectConfig} and not registered with {@code gameObjectService}: a bee type
     * is not an item, it has no texture or display name, and there is no instance of it to build.
     * {@code BssBadgeConfig} is the sibling shape.
     *
     * <p><b>It is read by two consumers from two packages</b>, which is why it is a config prefix and
     * not a constant: {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts} resolves a bee's
     * production and gather amounts through it, and
     * {@link dev.matswuuu.simulator.beeswarm.item.egg.config.BssCertainEggConfig} derives one certain
     * egg per entry from it.
     */
    private ConfigSupplier<BssBeeTypeConfig> beeTypeConfig;

    /**
     * The four declared eggs, on {@code simulator.beeswarm.item.base.egg} — the sixth {@code item}
     * prefix after the tool, the armour, the amulet and the special items, and the first at
     * {@code ...item.base.} rather than {@code ...item.shopItem.}.
     *
     * <p>The prefix is the one the migration tool had already reserved for the monolith's
     * {@code beeswarm/item/egg.yml}. It sits at {@code item.base} rather than {@code item.shopItem}
     * because the monolith's key path was {@code item.base.egg} — the eggs are not shop goods in that
     * file, they are a {@code base} catalogue, and the migration tool derived the target from the key
     * rather than from the folder.
     *
     * <p>Only the four declared eggs. The thirty-seven generated certain eggs come from a SECOND
     * {@code gameObjectService.registerConfig} of {@link BssCertainEggConfig} — see its class comment
     * for why they are computed rather than written out.
     */
    private ConfigSupplier<BssEggConfig> eggConfig;

    /**
     * The treat catalogue, on {@code simulator.beeswarm.item.base.treat} — the eighth {@code item}
     * prefix after the tool, the armour, the amulet, the special items and the egg, and the second
     * one at {@code ...item.base.}.
     *
     * <p>The prefix is the one {@code tools/migrate-configs} had already reserved for the monolith's
     * {@code item.base.treat}, used verbatim, for {@link BssEggConfig}'s reason: the monolith's key
     * path was {@code item.base.treat}, so the target derives from the key rather than the folder.
     *
     * <p>It was {@code deferred | later} until this slice because the subsystem it configures did not
     * exist. All nine treats are here now, and the thing that reads them is
     * {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreatFeedService} — the writer of
     * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry#getBond()}, which nothing
     * in {@code plugin/src/main} had written since Task 8. Every bee on this platform had been level 1
     * because of that.
     *
     * <p><b>A second {@code ...item.base.} prefix rather than one bean holding both
     * {@code item.base} families</b>, for the reason the egg family is two: one class per prefix.
     */
    private ConfigSupplier<BssTreatConfig> treatConfig;

    /**
     * The jelly catalogue, on {@code simulator.beeswarm.item.base.jelly} — the ninth {@code item}
     * prefix and the sibling of {@link #treatConfig}.
     *
     * <p>Reserved for the monolith's {@code item.base.jelly} and used verbatim. Both shipped jellies
     * are here; what they <em>do</em> is {@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService}'s,
     * and its exclusions are named in that class's javadoc.
     */
    private ConfigSupplier<BssJellyConfig> jellyConfig;

    /**
     * The {@code item.base.other} catalogue, on {@code simulator.beeswarm.item.base.other} — the
     * fourth {@code item.base.} prefix and the sibling of {@link #jellyConfig}.
     *
     * <p>Derived from the monolith's key path rather than from the file's name or folder, and this is
     * the file {@code tools/migrate-configs}' own {@code document_keys} docstring quotes as its
     * example: {@code beeswarm/item/inventory.yml} sits at {@code item.base.other}, because
     * {@code item → base → other} is the deepest single-child chain in it. So the prefix is
     * {@code ...item.base.other} and <b>not</b> {@code ...item.inventory}.
     *
     * <p>It was {@code deferred | later} until this slice, and its one entry is {@code ant-pass} — the
     * item the ant accessor's rule spends and the one {@code configs/structure.yml}'s
     * {@code items: {ant-pass: 1}} hands out. Both of those refusals are closed by it. The other three
     * of the monolith's four entries ({@code ticket}, {@code slime}, {@code star-essence}) are
     * <b>not</b> here and {@code configs/otherItem.yml}'s header names each with its reason; the tool's
     * own table records the file as {@code partial} rather than {@code migrated} for that reason.
     */
    private ConfigSupplier<BssOtherItemConfig> otherItemConfig;

    /**
     * The bee-feeding numbers, on {@code simulator.beeswarm.bee.feed} — the one game prefix that is a
     * <b>child</b> of another, and the tenth prefix in this module.
     *
     * <p>{@code beeswarm/bee/bee.yml} and {@code beeswarm/bee/beeType.yml} both collapse onto
     * {@code beeswarm.bee}, {@link BssBeeTypeConfig} already binds there, and
     * {@code ConfigurationService.registerConfig} binds one class at one prefix — so the favourite-treat
     * multiplier needed a prefix of its own. Nesting rather than a sibling so the file stays
     * {@code configs/bee.yml}; Jackson 3 ignores the unknown {@code feed} key when
     * {@code BssBeeTypeConfig} binds, in production and in the test mirror alike.
     *
     * <p>The other four keys of that monolith file are <b>not</b> here and
     * {@link BssBeeFeedConfig} says which and why. This is why {@code bee.yml} is {@code partial}
     * rather than {@code migrated} in the migration tool's table.
     */
    private ConfigSupplier<BssBeeFeedConfig> beeFeedConfig;

    /**
     * The modifier catalogue and its upgrade economy, on {@code simulator.beeswarm.item.modifier} —
     * the tenth {@code item} prefix and the one whose content is <b>computed</b>.
     *
     * <p>The prefix derives from the monolith's key path {@code beeswarm.item.modifier}, which is
     * what {@code tools/migrate-configs} would have derived from
     * {@code beeswarm/item/modifier/stat-modifier.yml} had it a rule for it; its
     * {@code beeswarm.item.modifier.upgrade-items}, {@code .upgrade-honey} and {@code .change-reward}
     * blocks and its {@code stat-modifiers:} map all sit on that one key, so one prefix names the
     * 320 generated definitions, the one declared one and the whole upgrade and trade economy. Five
     * prefixes would have moved the colour and gem lists into the file layout, which no Java code can
     * see.
     *
     * <p>Its bean is a {@code GameObjectConfig} whose {@code getDefinitions()} is the monolith's
     * {@code ItemModifierConfiguration.init()} — 8 colours × 8 gems × 5 rarities. See
     * {@link BssModifierConfig}.
     */
    private ConfigSupplier<BssModifierConfig> modifierConfig;

    /**
     * The forty modifier crates, on {@code simulator.beeswarm.item.lootbox} — the eleventh
     * {@code item} prefix, and the one whose relationship to the platform's own
     * {@code simulator.lootBox} needed a decision.
     *
     * <p><b>It is a new prefix because the platform's is world-shaped and this game's crate is
     * not.</b> {@code ConfigModule} binds the platform's {@code LootBoxConfig} at
     * {@code simulator.lootBox} and {@code LootBoxService} reads it, but
     * {@code initializeLootBox} resolves a {@code WorldPoint} baked into a world map, sets the block
     * to {@code BARRIER}, spawns an invisible {@code ArmorStand} and requires a Wada
     * {@code WorldText}. None of those three is declarable from this repository, so the modifier
     * crates could not go there even if they should: forty missing map points is forty
     * {@code requireLocation} throws inside {@code SimulatorModule.preInit()}.
     *
     * <p><b>The platform's machinery is still used</b>, which is the reason this is a slice and not a
     * paragraph: {@link dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxHandler} picks
     * with {@code WeightedRandomPicker} — the class {@code LootBoxService.roll} itself constructs —
     * and grants through {@code gameObjectService.create}. {@code configs/lootboxModifier.yml} has
     * the long form.
     */
    private ConfigSupplier<BssModifierLootboxConfig> modifierLootboxConfig;

    /**
     * The prefix of each ability config, in the same order as {@link #abilityConfigs}.
     *
     * <p>Two parallel lists rather than a {@code Map<ConfigSupplier<?>, String>}: {@code
     * ConfigSupplier} has no usable identity beyond {@code equals}, the lookup happens once per
     * {@link #getAbilityKinds()} call, and two lists keep the halves in construction order by
     * construction rather than by agreement.
     */
    private final List<String> abilityKinds = new ArrayList<>();

    /**
     * The eighteen ability beans, in {@link #abilityKinds} order. See {@link AbilityConfig} for why
     * there is one per kind and {@link #getAbilityKinds()} for who reads them.
     */
    private final List<ConfigSupplier<? extends AbilityConfig>> abilityConfigs = new ArrayList<>();

    /**
     * The nine enemy mobs, on {@code simulator.beeswarm.mob} — the first prefix this module
     * registers under {@code mob}.
     *
     * <p>The prefix is the one {@code tools/migrate-configs} had already reserved for the monolith's
     * {@code beeswarm/mob/*.yml}: those nine files all declared the single key {@code mob.enemy},
     * and {@code document_keys} collapses a key whose value is a list, so all nine rows of the
     * generated checklist point at {@code simulator.beeswarm.mob} and nothing at a per-mob prefix.
     * The child key is {@code mobs} because {@code ConfigurationService.registerConfig} binds one
     * class at one prefix and a class cannot be a list — the same shape as
     * {@code simulator.beeswarm.bee.beeTypes}.
     *
     * <p><b>Nothing reads this supplier yet, and that is the finding rather than an oversight.</b>
     * See {@link dev.matswuuu.simulator.beeswarm.entity.mob.EnemyMobService}'s class comment for the
     * four-link spawn chain and which links this repository has: the catalogue is ported, the map
     * point lookup is ported, and the two that would make a mob exist — the NMS entity and the
     * {@code spawnArea} geometry — do not exist on this platform. The prefix is registered so the
     * nine definitions bind and validate at boot rather than sitting in a file nothing reads, and
     * {@code BssEnemyMobWiringTest} pins that no handler consumes it yet.
     */
    private ConfigSupplier<EnemyMobConfiguration> enemyMobConfig;

    /**
     * The ten structures, on {@code simulator.beeswarm.structure}.
     *
     * <p>The monolith's <b>seven</b> structure files all declared the bare key {@code structure}, so
     * one list on one prefix is the only shape that can hold them. See {@code configs/README.md} for
     * why the file a value lives in is a convention rather than a binding rule, and
     * {@code configs/structure.yml} for the four keys that are gone and why three of them were dead
     * in the monolith too.
     *
     * <p>{@code @NotEmpty}, so a structure catalogue that parses but declares nothing is a startup
     * failure rather than a server with no NPCs and no diagnostic.
     */
    private ConfigSupplier<StructureConfig> structureConfig;

    /**
     * The sprout catalogue, on {@code simulator.beeswarm.sprout} — one prefix for the monolith's
     * <b>eight</b> files.
     *
     * <p>All eight declared the bare key {@code sprout}: {@code sprout.yml} for the weights, the two
     * durations and {@code sproutChances}, and one {@code <kind>-sprout.yml} per kind declaring
     * {@code sprout.type.<kind>}. Eight files on one key path is the same situation the structure
     * prefix resolved, and for the same reason: {@link ConfigurationService} binds one class at one
     * prefix, so {@code type} has to be a member of one bean rather than a second binding.
     *
     * <p>It is a <b>supplier and not a bean</b> everywhere it is read, for the reason every other
     * non-item catalogue here is: {@code reload()} rebinds the prefix into a fresh instance, so a
     * captured bean would freeze the weights, the durations and the seven drop tables until the next
     * restart. {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService} reads
     * {@code get()} per draw and per pop, which is also what makes a {@code /sim reload} that
     * rebalances a table take effect on the next sprout rather than at the next restart.
     *
     * <p>Not in {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES}: nothing here grants
     * a stat, and listing a prefix that yields zero references is a build failure rather than
     * coverage.
     */
    private ConfigSupplier<SproutConfig> sproutConfig;

    /**
     * The flame, on {@code simulator.beeswarm.flame} — the prefix
     * {@code tools/migrate-configs} had already reserved for the monolith's {@code beeswarm/flame.yml},
     * whose key path is the bare {@code beeswarm.flame}, so {@code GAME_ROOTS}' catch-all derives the
     * same string and no rule override was needed.
     *
     * <p>It was {@code deferred | later} until this slice because the subsystem it configures did not
     * exist. What reads it now is {@link dev.matswuuu.simulator.beeswarm.flame.FlameService} (both
     * spawn multipliers, the lifetime, the disc size and the whole heat container),
     * {@link dev.matswuuu.simulator.beeswarm.flame.FlameGatherListener} (the spawn probability) and
     * nothing else.
     *
     * <p><b>The only game prefix in this module that grants a stat</b> — {@code flame-heat}'s two
     * buffs, which is why {@code simulator.beeswarm.flame} is in
     * {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES}. Both are declared
     * {@code type: flat} in {@code configs/stat.yml} and are written out here as {@code flat} for
     * that reason; see {@link dev.matswuuu.simulator.beeswarm.flame.FlameHeatProperties} for the
     * {@code Stat.canMerge} argument that makes it load-bearing rather than cosmetic.
     */
    private ConfigSupplier<FlameConfiguration> flameConfig;

    /**
     * The bubble, on {@code simulator.beeswarm.bubble} — the prefix the migration tool had already
     * reserved for {@code beeswarm/bubble.yml}, for {@link #flameConfig}'s reason.
     *
     * <p>Also {@code deferred | later} until this slice, and read by
     * {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleService} and
     * {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleGatherListener}. Its own class comment is
     * where the four ways a bubble differs from a flame are written down, because they are four ways
     * a <em>behaviour</em> differs and this is only where the numbers come from.
     *
     * <p><b>It grants no stat</b>, and that is a claim the suite enforces: neither
     * {@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} nor the per-prefix
     * "zero references" assertion lists this prefix, because listing a prefix that yields none is a
     * build failure rather than coverage.
     */
    private ConfigSupplier<BubbleConfiguration> bubbleConfig;

    /**
     * The phenomenon picker and period, on {@code simulator.beeswarm.phenomenon} — the prefix the
     * migration tool had already reserved for {@code beeswarm/phenomenon/phenomenon.yml}, whose key
     * path is the bare {@code beeswarm.phenomenon}.
     *
     * <p>Also {@code deferred | later} until the phenomenon slice, and read by
     * {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService} alone: it draws an id from
     * {@code probability} and waits {@code period} between draws. Nothing else reads a number here.
     *
     * <p><b>It grants no stat</b>, because the monolith's per-phenomenon {@code effect:} blocks are
     * not carried — there is no global-effect registry on this platform, and {@code effect/} is frozen.
     * So this prefix is absent from {@code ConfigResourcesTest}'s
     * {@code STAT_REFERENCING_PREFIXES}, which fails a listed prefix yielding zero references.
     */
    private ConfigSupplier<PhenomenonConfiguration> phenomenonConfig;

    /**
     * The draught's declaration, on {@code simulator.beeswarm.phenomenon.draught} — the migration
     * tool's own reserved prefix, used verbatim, and a <b>child</b> of {@link #phenomenonConfig} in
     * the same way {@link #beeFeedConfig} is a child of {@link #beeTypeConfig}.
     *
     * <p>Read by {@link dev.matswuuu.simulator.beeswarm.phenomenon.natural.DraughtPhenomenonHandler},
     * which is also the reader of {@code flameLifetimeMultiplier} — the value that finally writes
     * {@link dev.matswuuu.simulator.beeswarm.flame.FlameService}'s lifetime multiplier.
     *
     * <p>One class per prefix rather than one bean holding four lists, for the reason every other
     * family in this module does: {@code ConfigurationService.registerConfig} binds one class at one
     * prefix.
     */
    private ConfigSupplier<DraughtPhenomenon> draughtPhenomenonConfig;

    /**
     * The rain's declaration, on {@code simulator.beeswarm.phenomenon.rain} —
     * {@link #draughtPhenomenonConfig}'s sibling, and read by
     * {@link dev.matswuuu.simulator.beeswarm.phenomenon.natural.RainPhenomenonHandler}.
     *
     * <p><b>The one prefix in this module whose numbers reach three subsystems at once</b>:
     * {@code bubbleSpawnProbabilityMultiplier} into
     * {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleService}, {@code duration} into the
     * phenomenon deadline <em>and</em> into the wet deadline on every flower, and the storm flag.
     */
    private ConfigSupplier<RainPhenomenon> rainPhenomenonConfig;

    /**
     * The snow's declaration, on {@code simulator.beeswarm.phenomenon.snow} — and the first prefix in
     * this module that is registered <b>with no consumer</b>.
     *
     * <p>It exists anyway, and it is the fourth case of a convention this module already follows
     * three times ({@link #enemyMobConfig}, {@link #structureConfig}, {@link #beeFeedConfig}): a
     * config that binds and validates at boot is a file whose typo is a startup failure, whereas the
     * same file sitting unread is a file nobody has ever looked at.
     *
     * <p><b>What is missing is the handler, not the declaration.</b> Snow's two effects are a biome
     * rewrite that is refused as destructive and a flower freeze that needs a data class in the
     * frozen {@code field/} package; what would be left is {@code world.setStorm(true)}, and vanilla
     * renders rain for a storm on a temperate biome — a phenomenon announced as snow that rains is
     * worse than one that does not happen. See
     * {@link dev.matswuuu.simulator.beeswarm.phenomenon.configuration.SnowPhenomenon}.
     *
     * <p>Its entry and weight stay in {@link #phenomenonConfig}'s probability map, and
     * {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService} filters it out of the
     * picker with a warning.
     */
    private ConfigSupplier<SnowPhenomenon> snowPhenomenonConfig;

    /**
     * The ant challenge, on {@code simulator.beeswarm.challenge.ant} — the twenty-second game prefix,
     * and the first one whose file is a single monolith document at a bare {@code challenge.ant} key.
     *
     * <p>The prefix is the one {@code tools/migrate-configs} had already reserved for the monolith's
     * {@code beeswarm/challenge/ant.yml}, verbatim: the tool derives a target from a file's key path and
     * that one declared {@code challenge.ant}, so the reserved string already had the {@code .ant}. That
     * makes this a <b>child</b> prefix with no parent, the same shape as
     * {@link #draughtPhenomenonConfig} — the monolith's own tree has {@code challenge} at the top with
     * {@code ant} under it, and there is nothing else under either.
     *
     * <p><b>Not in {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES}: it grants no stat.</b>
     * The monolith's challenge config held a duration, a round ladder, a wave table and a reward table,
     * and the reward rows are all {@code ITEM} or {@code AMULET} — not a {@code Stat} or {@code StatRange}
     * leaf — so a {@code statReferencesMatchTheDeclaredStatTypes} walk would find zero references and
     * listing it would be a build failure rather than coverage. Same claim as {@link #snowPhenomenonConfig}
     * and {@link #enemyMobConfig}, and {@code BssAntChallengeWiringTest} asserts it from both sides.
     *
     * <p>Read as a <b>supplier</b> by
     * {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService}, for
     * {@link #sproutConfig}'s reason: the reward bands are rolled per challenge, so a captured bean would
     * freeze all eighteen rows until the next restart.
     */
    private ConfigSupplier<AntChallengeConfig> antChallengeConfig;

    /**
     * The easter celebration's dates, on {@code simulator.beeswarm.celebration.easter} — the
     * migration tool's own reserved prefix, used verbatim, and a <b>child</b> prefix with no parent
     * for {@link #antChallengeConfig}'s reason.
     *
     * <p>Read by {@link dev.matswuuu.simulator.beeswarm.celebration.CelebrationService} alone, once
     * a minute, and by nothing else. Three values cross this boundary: {@code name}, which keys the
     * service's active set, and the two dates whose strict comparisons decide when the bunnies stand
     * up and come down.
     *
     * <p><b>A {@link ConfigSupplier}, not a bound bean, and the sweep needs it live.</b>
     * {@code reload()} rebinds a prefix into a <em>fresh</em> instance, so a captured bean would
     * freeze the window at boot and a {@code /sim reload} moving the two dates would take effect only
     * after a restart. Reading through the supplier means an operator correcting the window does not
     * have to restart a server to try it — which matters more here than for any other prefix in this
     * module, because {@link
     * dev.matswuuu.simulator.beeswarm.celebration.configuration.EasterCelebrationConfiguration}'s
     * own javadoc records that the shipped dates closed in May 2025, so moving them is the
     * <em>first</em> thing anyone will want to do with this file.
     *
     * <p>It grants no stat, so it is absent from {@code ConfigResourcesTest}'s
     * {@code STAT_REFERENCING_PREFIXES} — which fails a listed prefix yielding zero references, so
     * listing it would be a build failure rather than coverage.
     */
    private ConfigSupplier<EasterCelebrationConfiguration> celebrationConfig;

    public BeeSwarmConfigModule(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    protected ConfigProvider createConfigProvider(ConfigFormatRegistry formatRegistry) {
        return new ClasspathConfigProvider("configs", formatRegistry).filter(getConfigFilter());
    }

    @Override
    public Predicate<Path> getConfigFilter() {
        return ROOT_MATCHER::matches;
    }

    @Override
    protected void registerConfigs(ConfigurationService service) {
        super.registerConfigs(service);
        // The platform's 27 prefixes are registered by ConfigModule; Task 9's field prefix is
        // the first of Wave 1's, Task 17's tool prefix the first of Wave 2's, Task 18's armour
        // and Task 19's amulet prefixes the second and third, Task 24's badge prefix the
        // fourth, Task 27's special-item prefix the fifth, the bee-type and egg prefixes the
        // sixth and seventh, and this slice's treat, jelly and bee-feed prefixes the eighth,
        // ninth and tenth. Ten beans rather than one with nine lists, because the platform
        // binds one class per prefix - see BssArmorConfig and BssSpecialItemConfig.
        this.fieldConfig = service.registerConfig(FieldConfig.class, "simulator.beeswarm.field");
        this.itemConfig = service.registerConfig(BssItemConfig.class, "simulator.beeswarm.item.shopItem.tool");
        this.armorConfig = service.registerConfig(BssArmorConfig.class, "simulator.beeswarm.item.shopItem.armor");
        this.amuletConfig = service.registerConfig(BssAmuletConfig.class, "simulator.beeswarm.item.shopItem.amulet");
        // The sprinkler catalogue, the fourth shopItem prefix and the fifth item family to bind
        // one. See the field's javadoc: nothing collided, the type key was droppable, and unlike
        // its four siblings its three stats have a reader that runs every second.
        this.sprinklerConfig = service.registerConfig(BssSprinklerConfig.class, "simulator.beeswarm.item.shopItem.sprinkler");
        this.specialItemConfig = service.registerConfig(BssSpecialItemConfig.class, "simulator.beeswarm.item.special");
        this.badgeConfig = service.registerConfig(BssBadgeConfig.class, "simulator.beeswarm.badge");
        this.beeTypeConfig = service.registerConfig(BssBeeTypeConfig.class, "simulator.beeswarm.bee");
        this.eggConfig = service.registerConfig(BssEggConfig.class, "simulator.beeswarm.item.base.egg");
        this.treatConfig = service.registerConfig(BssTreatConfig.class, "simulator.beeswarm.item.base.treat");
        this.jellyConfig = service.registerConfig(BssJellyConfig.class, "simulator.beeswarm.item.base.jelly");
        // The fourth item.base. prefix, on the key path the migration tool derives rather than the
        // file's name: beeswarm/item/inventory.yml is at item.base.other. See the field's javadoc.
        this.otherItemConfig = service.registerConfig(BssOtherItemConfig.class,
                "simulator.beeswarm.item.base.other");
        this.modifierConfig = service.registerConfig(BssModifierConfig.class, "simulator.beeswarm.item.modifier");
        this.modifierLootboxConfig = service.registerConfig(BssModifierLootboxConfig.class, "simulator.beeswarm.item.lootbox");
        // The child prefix of simulator.beeswarm.bee, and the only one this module has. Safe in both
        // directions because Jackson 3 ignores an unknown property by default; see BssBeeFeedConfig.
        this.beeFeedConfig = service.registerConfig(BssBeeFeedConfig.class, "simulator.beeswarm.bee.feed");

        // The nine enemy mobs, on simulator.beeswarm.mob. The first prefix under `mob`, and the
        // prefix tools/migrate-configs had already reserved for the monolith's nine mob files, all
        // of which declared the single key `mob.enemy`. Registered so the
        // definitions BIND and VALIDATE at boot rather than sitting in a file nothing reads -
        // nothing consumes them yet, which is this field's javadoc and BssEnemyMobWiringTest's
        // subject, not a reason to leave the catalogue out of the tree.
        this.enemyMobConfig = service.registerConfig(EnemyMobConfiguration.class,
                "simulator.beeswarm.mob");

        // The ten structures, on the one prefix that replaces the monolith's seven files. The
        // eleventh Wave 3 prefix, and the first whose entries are a discriminated union rather than
        // a GameObject catalogue: nothing here is a purchasable or grantable thing, so there is no
        // GameObjectConfig and no registry - the structures are read by name off StructureService.
        this.structureConfig = service.registerConfig(StructureConfig.class,
                "simulator.beeswarm.structure");

        // The sprout catalogue, the fourteenth game prefix and the twelfth since the migration tool
        // ran out of reserved strings. Eight monolith files on one bare `sprout` key path, so one
        // prefix - the same shape the ten structures above took, and the same reason
        // ConfigurationService binds one class at one prefix.
        //
        // It is `configModule.getSproutConfig()` at the use site rather than `.get()`: the service
        // reads per draw and per pop so a /sim reload that rebalances a drop table lands on the next
        // sprout. Nothing else in this method reads a supplier's value at registration time.
        this.sproutConfig = service.registerConfig(SproutConfig.class,
                "simulator.beeswarm.sprout");

        // The flame and the bubble, the twelfth and thirteenth Wave 3 prefixes and the last two the
        // migration tool had reserved and left `deferred | later`. Neither is a GameObjectConfig:
        // a flame is a position, a lifetime and a multiplier, and a bubble is those three without
        // the flower set - nothing grants one, nothing buys one, and there is no factory to build
        // one because there is no instance of it to build. `BssBeeTypeConfig` is the sibling shape.
        //
        // They are two prefixes rather than one bean holding two lists because they are two
        // subsystems with two registries and two sweeps; `ConfigurationService` binds one class at
        // one prefix in any case.
        this.flameConfig = service.registerConfig(FlameConfiguration.class,
                "simulator.beeswarm.flame");
        this.bubbleConfig = service.registerConfig(BubbleConfiguration.class,
                "simulator.beeswarm.bubble");

        // The phenomenon system: a root prefix holding the picker and the period, and three child
        // prefixes holding one declaration each. Four prefixes rather than one bean with four lists,
        // because ConfigurationService.registerConfig binds one class at one prefix - the same rule
        // every ability kind and every `shopItem` family here obeys, and the same rule the monolith's
        // own key paths obey (`phenomenon.yml` is `beeswarm.phenomenon`; its three siblings are
        // `beeswarm.phenomenon.<id>`). They share ONE FILE, `configs/phenomenon.yml`, exactly as the
        // eighteen abilities share `configs/ability.yml`.
        //
        // `snow` is registered with NO consumer and that is the module's existing convention rather
        // than an oversight - see snowPhenomenonConfig's javadoc. `goo-slime` is NOT registered and
        // its file is not migrated: every one of its four numbers is a spawn parameter for a
        // subsystem that does not exist, so there is no bean to bind and nothing for a bound bean to
        // be read by. Its id stays in the probability map below, which PhenomenonService filters.
        this.phenomenonConfig = service.registerConfig(PhenomenonConfiguration.class,
                "simulator.beeswarm.phenomenon");
        this.draughtPhenomenonConfig = service.registerConfig(DraughtPhenomenon.class,
                "simulator.beeswarm.phenomenon.draught");
        this.rainPhenomenonConfig = service.registerConfig(RainPhenomenon.class,
                "simulator.beeswarm.phenomenon.rain");
        this.snowPhenomenonConfig = service.registerConfig(SnowPhenomenon.class,
                "simulator.beeswarm.phenomenon.snow");

        // The ant challenge. `simulator.beeswarm.challenge.ant` is the prefix
        // tools/migrate-configs had already reserved - the monolith's file declared the bare key
        // `challenge.ant`, so the tool's own target already had the `.ant`. A CHILD prefix with no
        // parent, the same shape as the three phenomenon declarations above, and the file is the
        // monolith's one document copied verbatim.
        //
        // Not in ConfigResourcesTest's STAT_REFERENCING_PREFIXES: its eighteen reward rows are all
        // ITEM or AMULET, never a Stat leaf, so a walk would find zero references and listing it
        // would be a build failure rather than coverage. BssAntChallengeWiringTest asserts that from
        // both sides.
        this.antChallengeConfig = service.registerConfig(AntChallengeConfig.class,
                "simulator.beeswarm.challenge.ant");

        // The easter celebration, on `simulator.beeswarm.celebration.easter` - the prefix
        // tools/migrate-configs had ALREADY RESERVED for `beeswarm/celebration/easter.yml`, verbatim,
        // because the tool derives a target from a file's key path and that one declared exactly
        // this path. So configs/celebration.yml is the monolith's document with the root renamed and
        // nothing else touched.
        //
        // A CHILD prefix with no parent, the same shape as antChallengeConfig above and as the three
        // phenomenon declarations: there is no `simulator.beeswarm.celebration` parent because the
        // monolith's tree has `celebration` at the top with nothing but `easter` under it, so a
        // parent prefix would be a bean invented for this project.
        //
        // NOT in ConfigResourcesTest's STAT_REFERENCING_PREFIXES, and not for the ant challenge's
        // reason but the egg family's: this prefix holds three values - a name and two dates - and
        // no Stat leaf anywhere, so a walk would find zero references and listing it would be a build
        // failure rather than coverage. The reward the celebration PAYS is a GameObject
        // (certain-egg-easter, generated by BssCertainEggConfig from simulator.beeswarm.bee), which
        // is not a stat and is declared by no config file. BssCelebrationWiringTest asserts this
        // from both sides.
        this.celebrationConfig = service.registerConfig(EasterCelebrationConfiguration.class,
                "simulator.beeswarm.celebration.easter");

        // The eighteen bee-ability prefixes. One bean per kind, because the eighteen kinds have
        // eighteen different shapes and ConfigurationService.registerConfig binds one class at one
        // prefix - dev.matswuuu.simulator.beeswarm.ability.AbilityConfig argues why a single
        // polymorphic bean was not an option (it needs @JsonTypeInfo, and Jackson 3's annotations
        // live in com.fasterxml, which AGENTS.md forbids).
        //
        // Four of the sixteen monolith files - bearMorph, bomb, boost and vicious - all declared the
        // bare `hive.bee.abilities` key, and tools/migrate-configs could only reserve one
        // `simulator.beeswarm.ability` for them. Splitting them is the same fix BssArmorConfig
        // applied to `item.shopItem.armor.bag.list`, and the other twelve prefixes are the ones the
        // migration tool already reserved, verbatim.
        //
        // `festive-gift` is NOT here and its reason is worth one line: the monolith's
        // FestiveGift class has no YAML file anywhere in its tree, so there are no values to
        // migrate. Registering the prefix would bind a bean whose @NotEmpty list is empty and turn
        // reload() into a boot failure on a correct config.
        registerAbility(service, BeamStormConfig.KIND, BeamStormConfig.class);
        registerAbility(service, BearMorphConfig.KIND, BearMorphConfig.class);
        registerAbility(service, BombConfig.KIND, BombConfig.class);
        registerAbility(service, BoostAbilityConfig.KIND, BoostAbilityConfig.class);
        registerAbility(service, EasterBunnyConfig.KIND, EasterBunnyConfig.class);
        registerAbility(service, FlowerTsunamiAbilityConfig.KIND, FlowerTsunamiAbilityConfig.class);
        registerAbility(service, GlobConfig.KIND, GlobConfig.class);
        registerAbility(service, GumdropBarrageConfig.KIND, GumdropBarrageConfig.class);
        registerAbility(service, HeartWaveAbilityConfig.KIND, HeartWaveAbilityConfig.class);
        registerAbility(service, IceBlastAbilityConfig.KIND, IceBlastAbilityConfig.class);
        registerAbility(service, MarkConfig.KIND, MarkConfig.class);
        registerAbility(service, SoulAscenderAbilityConfig.KIND, SoulAscenderAbilityConfig.class);
        registerAbility(service, SoulReaperAbilityConfig.KIND, SoulReaperAbilityConfig.class);
        registerAbility(service, TokenLinkConfig.KIND, TokenLinkConfig.class);
        registerAbility(service, TriangulationAbilityConfig.KIND, TriangulationAbilityConfig.class);
        registerAbility(service, ImpaleConfig.KIND, ImpaleConfig.class);
        registerAbility(service, ShootingSpikeConfig.KIND, ShootingSpikeConfig.class);
        registerAbility(service, WaterAbilityConfig.KIND, WaterAbilityConfig.class);
    }

    /**
     * Every ability prefix, paired with its kind.
     *
     * <p>The kind is written next to the {@code registerConfig} call that creates the supplier, so
     * the two facts that have to agree — the prefix and the bean's
     * {@link AbilityConfig#kind()} — are on the same line, and
     * {@link dev.matswuuu.simulator.beeswarm.ability.AbilityService#byName()} fails boot if they
     * ever stop agreeing.
     *
     * <p>{@link ConfigSupplier} does not expose its prefix: its whole surface is {@code get()} and
     * {@code onReload}, and it is deliberately not asked to. That is why the kind is a second list
     * rather than read back off the supplier — and why {@link #registerAbility}
     * appends to both in one place, since two hand-written lists would be two things to forget.
     *
     * <p>Order is {@code configs/ability.yml}'s order. Nothing depends on it — the catalogue is
     * indexed by name — but a stable order is what makes a duplicate-name error reproducible.
     */
    public List<AbilityKindConfig> getAbilityKinds() {
        List<AbilityKindConfig> kinds = new ArrayList<>(abilityConfigs.size());
        for (int i = 0; i < abilityConfigs.size(); i++) {
            kinds.add(new AbilityKindConfig(abilityKinds.get(i), abilityConfigs.get(i)));
        }
        return List.copyOf(kinds);
    }

    /**
     * Registers one ability kind and records the prefix it went to.
     *
     * @param kind   the prefix's last segment, which is also the constant the bean returns from
     *               {@link AbilityConfig#kind()}
     * @param config the bean to bind there
     */
    private void registerAbility(ConfigurationService service, String kind,
                                 Class<? extends AbilityConfig> config) {
        this.abilityConfigs.add(service.registerConfig(config, ABILITY_PREFIX + kind));
        this.abilityKinds.add(kind);
    }
}
