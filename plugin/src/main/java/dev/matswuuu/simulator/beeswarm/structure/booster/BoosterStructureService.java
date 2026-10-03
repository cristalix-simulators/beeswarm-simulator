package dev.matswuuu.simulator.beeswarm.structure.booster;

import dev.matswuuu.simulator.beeswarm.effect.BssFieldEffectService;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

/**
 * The monolith's {@code dev.matswuuu.beeswarm.structure.booster.PlayerPressBoosterListener}, whole.
 *
 * <pre>{@code
 *     var user = event.getGamePlayer();
 *     var structure = event.getStructure();
 *     var beesAmount = user.getBees().getAmount();
 *
 *     var field = fieldService.getRandomField(structure.getColor(), beesAmount);
 *     fieldEffectManager.execute(user, List.of(field), structure);
 * }</pre>
 *
 * <h2>This is the slice's only production caller of {@link BssFieldEffectService}</h2>
 *
 * <p>{@code BssFieldEffectService}'s own class comment says nothing reads it here and names two of
 * the monolith's three callers — {@code PlayerUseDiceItemListener} and {@code PlayerUseGlitterListener},
 * both item families this project has not ported. The third was this file. So the two halves of the
 * slice meet here: the effect service gains its first live producer, and
 * {@link BoosterStructure} is the reason {@code Booster} was the one structure that implemented
 * {@code FieldEffect}.
 *
 * <p>What it does with the answer is unchanged, and it is unchanged because it is
 * {@code BssFieldEffectService}'s own semantics: <b>one field, one container, and every previous
 * container of that effect id stopped first</b>. So pressing {@code booster-red} twice does not stack
 * two red boosts — it replaces the running one, which also means a red boost the player rolled
 * elsewhere is removed.
 *
 * <h2>A colour with no field is a refusal, and it used to be a crash</h2>
 *
 * <p>{@code getRandomField} returned {@code null} where the monolith's
 * {@code RandomUtil.getRandomElement} threw {@code IndexOutOfBoundsException}, and while the shipped
 * {@code field.yml} carried only four fields it carried no {@code BLUE} one at all — so
 * {@code booster-blue} was {@link StructureService.Outcome#NO_FIELD} for every player at every bee
 * count, silently. <b>That is closed.</b> All sixteen of the monolith's fields ship, and the four
 * {@code BLUE} ones are {@code blueflower} (gate 0), {@code bamboo} (5), {@code stump} (10) and
 * {@code pinetree} (15), so a blue press draws a field and starts its container.
 * {@code BoosterStructureServiceTest.boosterBlueActivatesOnARealBlueFieldFromTheShippedCatalogue}
 * asserts it end to end against the config the server loads, because the test's own
 * hand-wired catalogue omits BLUE on purpose to keep the refusal path reachable.
 *
 * <p>The refusal branch below therefore stays for a reason that is no longer the shipped config: a
 * {@code NO_FIELD} still costs the deadline (see {@link StructureService#press}) and a player is
 * still told nothing, because this project has no message utility and no i18n layer — the same
 * omission {@link dev.matswuuu.simulator.beeswarm.hive.PollenConversionService} records for its
 * own two messages. Raising one gate in {@code field.yml} is enough to reach it again, so the
 * branch is live code rather than dead code, and it stays covered from a hand-built catalogue.
 *
 * <p><b>Not one of the composition root's handed-out services</b>, for the rule that governs that
 * class: it is reachable from exactly one place, {@code BeeSwarmSimulatorModule.registerBeans()}
 * handing it to {@link StructureService#register}, and nothing else. A field there would be a
 * service with no second reader.
 *
 * <p><b>Threading: main thread.</b> The sole production caller is
 * {@link dev.matswuuu.simulator.beeswarm.structure.StructureNpcPlacer}'s NPC right-click callback.
 */
@Slf4j
public class BoosterStructureService implements StructureService.StructureRule {

    private final FieldService fieldService;
    private final BssFieldEffectService fieldEffectService;

    public BoosterStructureService(FieldService fieldService, BssFieldEffectService fieldEffectService) {
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.fieldEffectService = Objects.requireNonNull(fieldEffectService, "fieldEffectService");
    }

    /**
     * Boosts one random field of the booster's colour for fifteen minutes.
     *
     * <p>The one line {@code List.of(field)} is the monolith's: <b>exactly one field per press</b>,
     * not one per bee and not all of them. The count of how many containers started comes back from
     * {@link BssFieldEffectService#execute} and is logged rather than returned as the outcome,
     * because for a field effect the cap is {@code UNBOUNDED} and the answer is always 1 or 0 —
     * 0 only for a null field name, which cannot happen when {@code field} is non-null.
     */
    @Override
    public StructureService.Outcome apply(BeeSwarmPlayer player, Structure structure) {
        if (!(structure instanceof BoosterStructure booster)) {
            // Unreachable from StructureService, which dispatches on getType(); stated because a
            // cast that throws from inside a right-click handler is the failure this slice exists to
            // not have, and a named one is cheap.
            log.warn("A {} structure reached the booster rule.", structure.getType());
            return StructureService.Outcome.RULE_NOT_PORTED;
        }

        // getBees().size(), not a BEES_AMOUNT stat: the monolith's BeeList.getAmount() was the
        // count of bees a player owns, and PollenManager applies the identical gate to
        // Field.getBeesRequired() with size() - BEES_AMOUNT is "how many fly out at once", a
        // different number it explicitly does not read.
        Field field = this.fieldService.getRandomField(booster.getColor(), player.getBees().size());
        if (field == null) {
            log.debug("Player {} pressed {} with no field of colour {} open to them.",
                    player.getId(), structure, booster.getColor());
            return StructureService.Outcome.NO_FIELD;
        }

        int started = this.fieldEffectService.execute(player, List.of(field), booster.toFieldEffect());
        log.debug("Player {} pressed {}: {} container(s) of '{}' started on {}.",
                player.getId(), structure, started, booster.getEffectId(), field.getName());
        return StructureService.Outcome.ACTIVATED;
    }
}