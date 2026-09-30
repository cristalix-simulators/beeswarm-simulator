package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;

import java.util.UUID;

/**
 * Builds a {@link BssAmulet} from an {@link AmuletDefinition}, and re-applies a definition to an
 * amulet that already exists.
 *
 * <h2>The one thing it does not do, and why that is the load-bearing half</h2>
 *
 * <p>{@link ToolItemFactory#normalize} and {@link ArmorItemFactory#normalize} both finish with
 * <b>clearing the item's stats and re-adding the definition's</b>, because a tool's and a mask's
 * buffs <em>are</em> config. An amulet's are not: they were rolled once, from
 * {@link AmuletDefinition#getBuffs()} ranges, when the amulet was generated, and
 * {@link BssAmulet#getOriginalStats()} is where the result lives. Copying the definition's numbers
 * here would do one of two wrong things — either fill every amulet with a
 * {@code min}-or-{@code max} placeholder, or re-roll on every login and every
 * {@code /sim reload}, so a player's amulet would reroll while they watched and a stat screen
 * would change under them. So {@link #normalize} <b>enriches what the instance already has and
 * leaves its values alone</b>.
 *
 * <p>The consequences are all deliberate and all pinned by {@code BssAmuletDefinitionTest}:
 *
 * <ul>
 *   <li><b>{@link #create} produces an amulet with no buffs.</b> That is the monolith's
 *       {@code new Amulet()} before {@code AmuletService.generate} called
 *       {@code setOriginalStats}; the roll itself needs a {@code Random} and the player's
 *       currently equipped amulet of the same kind, so it belongs to the stardust wave. An amulet
 *       from {@code GameObjectService.create} is therefore a correctly named, correctly kinded,
 *       correctly levelled amulet that grants nothing yet — not a defect, but the seam.</li>
 *   <li><b>{@code normalize} is idempotent for a different reason than its siblings'.</b> The tool's
 *       and the mask's are idempotent because they replace a list wholesale. This one is
 *       idempotent because {@link BssAmulet#rescale()} recomputes from the originals every time, so
 *       running {@code normalize} three times leaves the same numbers as running it once.</li>
 *   <li><b>The {@link StatService} is still not decoration.</b> Every buff the roll produced was
 *       built by hand and has no {@code displayName}, and
 *       {@code Stat.getWithName()} — which is what {@code HasStats.getDisplayStats()} and therefore
 *       {@link BssItem#getExtraDescription()} render — is
 *       {@code displayName + " " + color + value}. An un-enriched buff renders the literal string
 *       {@code "null +0.15"}. {@link BssEquipmentTest} proves the same thing for a tool, where the
 *       buff comes from the config; here it is the only place a restored amulet's numbers can be
 *       enriched at all.</li>
 * </ul>
 *
 * <p>Enriching <em>in place</em> rather than on copies is the third family's one divergence from
 * {@code Stat#copy()}: {@code originalStats} is the instance's own state rather than the
 * definition's, so there is nothing to alias and {@code rescale()} copies on the way out anyway.
 * A roll that replaced the originals with un-enriched ones would be corrected by the next
 * {@code normalize}, which is every login.
 */
public class AmuletItemFactory implements GameObjectFactory<AmuletDefinition, BssAmulet> {

    private final StatService statService;

    public AmuletItemFactory(StatService statService) {
        this.statService = statService;
    }

    @Override
    public Class<?> getDefinitionType() {
        return AmuletDefinition.class;
    }

    @Override
    public BssAmulet create(AmuletDefinition definition) {
        BssAmulet amulet = new BssAmulet();
        amulet.setName(definition.getName());
        // Fresh identity and timestamp here rather than in normalize: normalize runs on every login
        // and every reload, and an amulet that got a new UUID on each would be unreachable by
        // getItem(UUID) between one reload and the next, and its timeCreated would be the login
        // time rather than the roll's. create() is the monolith's AmuletService.generate, and it is
        // the only place either fact is established.
        amulet.setId(UUID.randomUUID());
        amulet.setTimeCreated(System.currentTimeMillis());
        normalize(definition, amulet);
        return amulet;
    }

    @Override
    public void normalize(AmuletDefinition definition, BssAmulet amulet) {
        if (!definition.supports(amulet)) {
            return;
        }

        // The display name falls back to the name, for ToolItemFactory's reason: the monolith
        // formatted it from the name through an i18n pattern and this project has no i18n layer, so
        // a null would leave the client with no name at all. (The monolith's Amulet.getLocalizedName
        // overrode that with the level - String.format(AMULET_LEVEL_LOCALIZED_NAME, id) - which is
        // a text pass's problem and not this one's; the level is on the item for whoever draws it.)
        String displayName = definition.getDisplayName();
        amulet.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        // Coerced rather than copied, for both siblings' reason: the monolith's
        // EquipableItem.getDescription() returned "" for every equipable, and a client must never
        // have to render a null.
        String description = definition.getDescription();
        amulet.setDescription(description == null ? "" : description);
        amulet.setTextureDisplay(definition.getTextureDisplay());
        amulet.setItemDisplay(definition.getItemDisplay());
        // Written on every normalize rather than only on create, so a kind edited in the config
        // reaches an owned amulet through the same reload path that reaches its display name. The
        // monolith read it off the definition at generate time and kept it on the instance.
        amulet.setKind(definition.getKind());

        // Enrich the ROLLED values in place, then rebuild the effective list from them. Not the
        // definition's ranges: those have no value until something rolls them, and rolling here
        // would mean every login rerolled every amulet a player owns.
        for (Stat rolled : amulet.getOriginalStats()) {
            statService.enrich(rolled);
        }
        amulet.rescale();
    }

}
