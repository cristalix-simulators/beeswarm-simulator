package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Applying a {@link BssFieldEffect} to one or more fields. The monolith's
 * {@code dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldEffectManager}, whole.
 *
 * <h2>The monolith's body, in the same order</h2>
 *
 * <pre>{@code
 *     public void execute(User gamePlayer, Collection<Field> fields, FieldEffect fieldBoostItem) {
 *         var effectName = fieldBoostItem.getEffectId();
 *         var userEffects = gamePlayer.getEffects();
 *         if (userEffects.containsKey(effectName)) {
 *             for (var v : Set.copyOf(userEffects.get(effectName)))
 *                 effectService.stopEffect(gamePlayer, v);
 *         }
 *         for (var field : fields)
 *             new EffectStartEvent<>(gamePlayer, fieldBoostItem.getContainer(field.getName())).callEvent();
 *     }
 * }</pre>
 *
 * <p>So: <b>one effect id, N fields, and every previous application of that id is stopped first</b>.
 * That is not a refresh — it is a replacement, and the difference is observable. A second
 * {@code loaded-dice} rolled on the sunflower field removes the first one's container from the
 * clover too, so a player can never hold a boost on a field they have since rolled elsewhere. The
 * three dice share one effect id (the monolith's {@code DiceItem} constructor sets
 * {@code "dice-boost"}), which is what makes the replacement work across all three.
 *
 * <h2>What the monolith's two event listeners do here: nothing, and that is named</h2>
 *
 * <p>{@code FieldEffectManager} also had {@code onUserEffectStart} and {@code onUserFieldEffectEnd},
 * and both existed only to send a client payload — {@code MessageChannel.FIELD_BOOST_ADD} with the
 * field's bounding box and centre, and {@code FIELD_BOOST_REMOVE} with the field name. They are
 * the counterpart of {@code mod-ui/particle/field/FieldBoostService}, a client class.
 * {@code BssChannel} is frozen, the {@code mod} module is a twelve-line entrypoint, and this
 * project builds no UI — so neither payload is sent and <b>no channel was added</b>. The server
 * half below is complete without them; a client that arrives wanting the visual needs a listener
 * here, and the two lines to write are the two above.
 *
 * <h2>Its first production caller arrived with the structure booster</h2>
 *
 * <p>This paragraph used to say nothing read it in this repository. <b>The third of the monolith's
 * three callers is {@code PlayerPressBoosterListener}</b>, and it is now
 * {@link dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructureService}, registered on
 * {@link dev.matswuuu.simulator.beeswarm.structure.StructureService} by the composition root. The
 * other two - {@code PlayerUseDiceItemListener} and {@code PlayerUseGlitterListener}, item use
 * handlers for two item families this project has not ported (see {@link BssFieldEffect}'s note on
 * {@code item/}) - are still absent, and they are the dice and the glitter.
 *
 * <p>That makes this the one field effect with a producer at all. It also makes the {@code Booster}
 * structure's own existence load-bearing in a new way: the monolith's {@code Booster implements
 * FieldEffect} so the structure could be handed straight to {@code execute}, and
 * {@link dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructure#toFieldEffect()} is that
 * same shape with the one retyped buff spelled out.
 *
 * <h2>Not one of the composition root's handed-out services</h2>
 *
 * <p>Its one reader is {@link dev.matswuuu.simulator.beeswarm.structure.StructureService}, which
 * holds the booster rule in its own map - so it is a statement with no assignment in the composition
 * root, the same shape {@code AbilityService}, {@code BssEggHatchService} and
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreatFeedService} take.
 * {@link BssFieldEffectServiceTest} drives it directly as well.
 *
 * <p>What it <em>does</em> need is a {@link BssEffectService}, so the composition root builds that
 * one first and hands it here.
 */
@Slf4j
public class BssFieldEffectService {

    private final BssEffectService effectService;

    public BssFieldEffectService(BssEffectService effectService) {
        this.effectService = Objects.requireNonNull(effectService, "effectService");
    }

    /**
     * Stops every running container of {@code effect}'s id and starts one per field in
     * {@code fields}.
     *
     * <p>Returns how many started, which is <b>not</b> {@code fields.size()} and that is the
     * interesting part: the stack cap is applied per effect id, and a field effect's cap is
     * {@link BssEffect#UNBOUNDED} in the monolith — {@code FieldEffect.getMaxAmount()} returned
     * {@code -1} — so all three of a loaded dice's fields start. A {@link BssFieldEffect} that
     * declares a cap still works, and then the answer can be smaller, which is why the caller gets
     * a count rather than assuming.
     *
     * @param fields the fields to boost, in order; a {@code null} element is skipped rather than
     *               throwing, because the caller drew them and a draw can come back empty
     */
    public int execute(BeeSwarmPlayer player, Collection<Field> fields, BssFieldEffect effect) {
        Objects.requireNonNull(effect, "effect");
        String effectId = effect.getEffectId();

        int stopped = effectService.stopAll(player, effectId);

        int started = 0;
        List<BssFieldEffectContainer> built = new ArrayList<>(fields.size());
        for (Field field : fields) {
            if (field == null || field.getName() == null) {
                continue;
            }
            BssFieldEffectContainer container = effect.toContainer(field.getName());
            built.add(container);
            if (effectService.start(player, container)) {
                started++;
            }
        }
        log.debug("Player {}: field effect '{}' replaced {} container(s) with {} of {}.",
                player.getId(), effectId, stopped, started, built.size());
        return started;
    }
}