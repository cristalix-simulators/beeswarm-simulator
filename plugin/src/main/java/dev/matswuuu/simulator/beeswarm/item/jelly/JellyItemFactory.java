package dev.matswuuu.simulator.beeswarm.item.jelly;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.game.GameObjectFactory;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Builds a {@link BssJelly} from a {@link JellyDefinition}, and re-applies a definition to a jelly
 * that already exists.
 *
 * <p>The second half is the load-bearing half and it is the same for all five item families:
 * {@code SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize} over
 * every inventory object on every login, which is what puts {@link BssJelly#getChances()} and
 * {@link BssJelly#getAvailableRarities()} on a jelly read back out of Mongo —
 * {@link dev.matswuuu.simulator.beeswarm.item.jelly.persistent.BssJellyDocument} stores the name and
 * the stack count and nothing else, so without a normalize the ladder is empty and
 * {@link BssJellyTransformService} has nothing to roll: a jelly that is in a player's inventory, saves,
 * loads correctly, and cannot be used. That is precisely the silent shape this port keeps being bitten
 * by.
 *
 * <p>So all three payload fields are copied unconditionally, including the ones that are empty on
 * purpose. A jelly restored without a normalize would have {@code chances} defaulting to an empty
 * {@link EnumMap} rather than null — the field initialiser — and would be refused by the empty ladder
 * with a message naming the jelly, which is the right failure; what is <b>not</b> right is a jelly that
 * refused because nothing had filled it in.
 *
 * <p><b>The quantity is deliberately not touched</b>, and {@code availableRarities} is <b>replaced</b>
 * rather than added to, for {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemFactory}
 * and {@link dev.matswuuu.simulator.beeswarm.item.TreatItemFactory}'s reasons respectively: the count
 * is the one field that is not config at all, and a set that only ever grows across reloads would
 * make a jelly refuse less and less often.
 *
 * <p><b>No {@code StatService},</b> for {@link dev.matswuuu.simulator.beeswarm.item.egg.BssEggFactory}'s
 * reason: a jelly grants no stat while it is held, so there is nothing to {@code enrich} and keeping
 * the dependency would be a constructor argument nothing reads.
 */
public class JellyItemFactory implements GameObjectFactory<JellyDefinition, BssJelly> {

    @Override
    public Class<?> getDefinitionType() {
        return JellyDefinition.class;
    }

    @Override
    public BssJelly create(JellyDefinition definition) {
        BssJelly jelly = new BssJelly();
        jelly.setName(definition.getName());
        // Here rather than in normalize, for the two families beside it's reason: normalize runs on
        // every login and every reload, and a stack that came back as one each time would quietly
        // refund a player their jellies.
        jelly.setQuantity(BssJelly.one());
        normalize(definition, jelly);
        return jelly;
    }

    @Override
    public void normalize(JellyDefinition definition, BssJelly jelly) {
        if (!definition.supports(jelly)) {
            return;
        }

        // The same display-name fallback as every other factory in this project, for the same reason:
        // the monolith formatted it from the name through an i18n pattern and this project has no
        // i18n layer, so a null would leave the client with no name at all.
        String displayName = definition.getDisplayName();
        jelly.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        String description = definition.getDescription();
        jelly.setDescription(description == null ? "" : description);
        jelly.setTextureDisplay(definition.getTextureDisplay());
        jelly.setItemDisplay(definition.getItemDisplay());
        jelly.setGiftedChance(definition.getGiftedChance());

        // An EnumSet rather than the definition's own Set instance, for BssAmulet's reason in short:
        // a shared collection would let a live jelly and a config bean diverge, and `normalize` runs
        // on every login. EnumSet is also what makes `availableRarities.contains(...)` — the whole of
        // the jelly's gate — an O(1) array index rather than a hash lookup.
        Set<BssBeeRarity> available = EnumSet.noneOf(BssBeeRarity.class);
        available.addAll(definition.getAvailableRarities());
        jelly.setAvailableRarities(new LinkedHashSet<>(available));

        // Copied wholesale rather than merged, so a reload that lowers a price lowers it on every
        // owned jelly instead of leaving the old price behind on the ones already in an inventory.
        // Same EnumSet reasoning, keyed by rarity.
        EnumMap<BssBeeRarity, Double> chances = new EnumMap<>(BssBeeRarity.class);
        chances.putAll(definition.getChances());
        jelly.setChances(chances);

        // The quantity is deliberately NOT touched. See the class comment.
    }

}