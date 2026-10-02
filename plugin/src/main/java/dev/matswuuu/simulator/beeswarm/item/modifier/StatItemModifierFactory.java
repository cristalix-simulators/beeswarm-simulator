package dev.matswuuu.simulator.beeswarm.item.modifier;

import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Builds a {@link BssStatItemModifier} from a {@link StatItemModifierDefinition}, and re-applies a
 * definition to a modifier that already exists.
 *
 * <h2>{@link #create} is the roll, and it happens here</h2>
 *
 * <p>The monolith's {@code ItemModifierService.createModifier(statModifierId)} looked the definition
 * up, generated a 32-character random name and called
 * {@code properties.createModifier(name)}, which drew {@code amount.getRandom()}, shuffled the stat
 * ranges and took that many. That drawing is {@link dev.matswuuu.simulator.stat.range.StatRangeSet#random()}
 * — the platform's own — so {@link #create} is a name, a UUID, a timestamp and
 * {@code definition.getStatRangeSet().random()}. Nothing else, and in particular <b>no second
 * implementation of the roll</b>: a copy of the shuffle-and-take here would be a second thing to
 * keep in step with {@code StatRangeSet}, and the one thing this slice exists to avoid.
 *
 * <p>The name is the definition's own, not a random string — {@link BssStatItemModifier}'s class
 * comment has the forcing argument, which is that {@code getName()} is the key
 * {@code GameObjectService.normalize} resolves a definition with.
 *
 * <h2>The one thing it does not do, and why that is the load-bearing half</h2>
 *
 * <p>{@link ToolItemFactory#normalize} and {@code ArmorItemFactory.normalize} both finish by
 * <b>clearing the item's stats and re-adding the definition's</b>, because a tool's and a mask's
 * buffs <em>are</em> config. A modifier's are not: they were rolled once, from
 * {@link StatItemModifierDefinition#getStatRangeSet()}, when the modifier was created, and
 * {@link BssStatItemModifier#getOriginalStats()} is where the result lives. Copying the definition's
 * ranges here would do one of two wrong things — either fill every modifier with a {@code min}-or-
 * {@code max} placeholder, or re-roll on every login and every {@code /sim reload}, so a player's
 * modifier would reroll while they looked at it and a stat screen would change under them. So
 * {@link #normalize} <b>enriches what the instance already has and leaves its values alone</b>.
 *
 * <p>The consequences are all deliberate and all pinned by the tests beside it:
 *
 * <ul>
 *   <li><b>{@link #create} rolls, so a modifier from {@code GameObjectService.create} grants real
 *       stats</b> — unlike {@code AmuletItemFactory.create}, whose roll was deferred to the stardust
 *       wave because it needed the player's currently equipped amulet. A modifier's roll needs
 *       nothing but a {@code Random} the caller supplies implicitly through {@code StatRange}.</li>
 *   <li><b>{@code normalize} is idempotent for the same reason the amulet's is</b>:
 *       {@link BssStatItemModifier#rescale()} recomputes from the originals every time, so running
 *       {@code normalize} three times leaves the same numbers as running it once.</li>
 *   <li><b>The {@link StatService} is not decoration.</b> Every stat the roll produced was built by
 *       hand and has no {@code displayName}, and {@code Stat.getWithName()} — which is what
 *       {@code HasStats.getDisplayStats()} and therefore
 *       {@link BssStatItemModifier#getExtraDescription()} render — is
 *       {@code displayName + " " + color + value}. An un-enriched rolled stat renders the literal
 *       string {@code "null +0.15"}. {@link BssEquipmentTest} proves the same thing for a tool, where
 *       the buff comes from the config; here it is the only place a restored modifier's numbers can
 *       be enriched at all.</li>
 *   <li><b>The rarity and the passives ARE overwritten</b>, because both are config:
 *       {@link BssStatItemModifier#getRarity()} is the upgrade cap and
 *       {@code getMaxLevel()} would otherwise be frozen at whatever the roll happened to carry,
 *       exactly as {@code BssTreat.bond} and {@code BssSpecialItem.kind} are overwritten.</li>
 * </ul>
 *
 * <p>Enriching <em>in place</em> rather than on copies is the third family's divergence from
 * {@code Stat.copy()}: {@code originalStats} is the instance's own state rather than the
 * definition's, so there is nothing to alias and {@code rescale()} copies on the way out anyway.
 * A roll that replaced the originals with un-enriched ones would be corrected by the next
 * {@code normalize}, which is every login.
 */
public class StatItemModifierFactory implements GameObjectFactory<StatItemModifierDefinition, BssStatItemModifier> {

    private final StatService statService;

    public StatItemModifierFactory(StatService statService) {
        this.statService = statService;
    }

    @Override
    public Class<?> getDefinitionType() {
        return StatItemModifierDefinition.class;
    }

    @Override
    public BssStatItemModifier create(StatItemModifierDefinition definition) {
        BssStatItemModifier modifier = new BssStatItemModifier();
        // The definition's name, and AmuletItemFactory's reason inverted: the monolith passed a
        // random 32-character string in and kept the definition key in a separate id field, but
        // getName() is what GameObjectService.normalize resolves a definition with, so a random name
        // would miss on every login. See BssStatItemModifier's class comment.
        modifier.setName(definition.getName());
        // Fresh identity and timestamp here rather than in normalize, for AmuletItemFactory's reason:
        // normalize runs on every login and every reload, and a modifier that got a new UUID on each
        // would be unreachable by getItem(UUID) between one reload and the next - and the modifier
        // map stores UUIDs, so it would unattach every reload. timeCreated would become the login
        // time rather than the roll's.
        modifier.setId(UUID.randomUUID());
        modifier.setTimeCreated(System.currentTimeMillis());
        // The roll BEFORE normalize, and the order is load-bearing: normalize is what enriches
        // `originalStats` and rescales, so rolling after it would leave every rolled stat with a null
        // displayName and a tooltip rendering the literal string "null +0.25". Nothing throws and
        // nothing logs - the stat grants correctly and only its NAME is missing - so it is exactly
        // the class of defect this class's own test had to be written to catch.
        //
        // This is the only call to StatRangeSet.random() in this repository: the monolith's
        // StatItemModifierDefinition.createModifier was this draw, statement for statement.
        Set<Stat> rolled = definition.getStatRangeSet().random();
        modifier.getOriginalStats().clear();
        modifier.getOriginalStats().addAll(rolled);

        // normalize enriches what is now on the instance and rescales from it, so the effective list
        // the provider reads is exactly the roll - level 1's multiplier is max(1, 1.02^0) == 1. There
        // is no second rescale here for that reason; adding one would be harmless but would make
        // "where do the two lists come into agreement" have two answers.
        normalize(definition, modifier);
        return modifier;
    }

    @Override
    public void normalize(StatItemModifierDefinition definition, BssStatItemModifier modifier) {
        if (!definition.supports(modifier)) {
            return;
        }

        // The display name falls back to the name, for ToolItemFactory's reason: the monolith
        // formatted it from the id through an i18n pattern and this project has no i18n layer, so a
        // null would leave the client with no name at all. Unlike the amulet there is no level in the
        // name to lose - the level is a separate field, which is where a text pass can put it.
        String displayName = definition.getDisplayName();
        modifier.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        // Coerced rather than copied, for both siblings' reason: the monolith's
        // AbstractItem.getDescription() had an i18n fallback that no client here can resolve, and a
        // client must never have to render a null.
        String description = definition.getDescription();
        modifier.setDescription(description == null ? "" : description);
        modifier.setTextureDisplay(definition.getTextureDisplay());
        modifier.setItemDisplay(definition.getItemDisplay());
        modifier.setRarity(definition.getRarity());
 // Into the instance's Set, from the definition's List - see
        // StatItemModifierDefinition.getPassives() for why the two are different types. This is the
        // line that turns a definition's block sequence into a deduplicated set, and it is the only
        // writer of the field outside Jackson.
        modifier.setPassives(new LinkedHashSet<>(definition.getPassives()));

        // Enrich the ROLLED values in place, then rebuild the effective list from them. Not the
        // definition's ranges: those have no value until something rolls them, and rolling here
        // would mean every login rerolled every modifier a player owns.
        for (Stat rolled : modifier.getOriginalStats()) {
            statService.enrich(rolled);
        }
        modifier.rescale();
    }

}