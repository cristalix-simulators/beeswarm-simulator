package dev.matswuuu.simulator.beeswarm.ability;

import dev.matswuuu.simulator.stat.Stat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * One ability, as the monolith's {@code dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility}
 * describes it — <b>minus the half that is not portable</b>.
 *
 * <h2>What was removed, and why it is the whole of {@code AbstractToken}</h2>
 *
 * <p>In the monolith {@code AbstractAbility extends AbstractToken}, and the parent held
 * {@code id}, {@code name}, {@code availablePlayers}, {@code expireAfter}, {@code spawnTime} and
 * {@code location}. Every one of those exists because <b>an ability <em>is</em> a token</b> there:
 * {@code ServerBeeAbilityHandler.getToken} built one per flight, handed it to
 * {@code TokenService.spawnToken}, and {@code TokenService.tick} later resolved it to a player by
 * intersecting {@code AxisAlignedBB}s and fired {@code UserCollectTokenEvent}.
 *
 * <p>That machinery is Wave 3. <b>It is now here and an ability still does not extend it</b>, and the
 * reason is the thing the ability slice got right for the wrong-sounding reason. Wave 3 ported the
 * token system — {@link dev.matswuuu.simulator.beeswarm.token.BssToken} and
 * {@link dev.matswuuu.simulator.beeswarm.token.TokenService} — and neither of the monolith's two
 * reasons for not porting it survived:
 *
 * <ul>
 *   <li>{@code AbstractToken.getBoundingBox()}'s {@code net.minecraft.server.v1_12_R1.AxisAlignedBB}
 *       and {@code PlayerUtil.getEntity(player).boundingBox} are gone, replaced by
 *       {@code BssToken.intersects(V3)} — the same two boxes written out in {@code double}s, because
 *       this platform is DiamondPaper 1.4.16 (1.17) and has no equivalent of either NMS type.</li>
 *   <li>{@code TokenService}'s three Spring beans are gone too, and so is the Spring event: the
 *       service takes two player-resolution functions and returns what it collected. There is no event
 *       bus here — the port has {@code EventService}, which is a scheduled arena lifecycle and not a
 *       bus — so the sixteen ability listeners are not ported either, and
 *       {@code CollectedToken} is the record they will be handed.</li>
 * </ul>
 *
 * <p><b>What still holds this class apart from {@code BssToken} is that one of them is shared.</b> In
 * the monolith every bee owned its own ability instance, so {@code AbilityService.createToken} could
 * mutate one into a token — set its location, add the player to {@code availablePlayers} — and the
 * definition went with it. Here there is one definition per catalogue entry, read by every player,
 * so a position on it would let one player's bee move every other player's token. {@code BssToken}
 * therefore <em>names</em> an ability and owns the per-flight state; {@link #getName()} is the only
 * field the two share.
 *
 * <p>So what is left is what an ability <em>is</em> rather than how it is delivered: a name, the
 * type it is eligible for, a sound key and a duration. Everything below this class that carries
 * numbers is a plain data holder, and nothing yet flies a bee to one — see
 * {@link dev.matswuuu.simulator.beeswarm.bee.handler.BeeAbilityHandler} for the chain contract and
 * {@code TokenService}'s class comment for the four missing inputs that keep the server half of the
 * handler unwritten.
 *
 * <h2>What was <em>not</em> removed</h2>
 *
 * <p>{@code localizedName} is gone because this project has no i18n layer (the monolith's
 * {@code getLocalizedName()} was {@code I18NPattern.BEE_ABILITY_LOCALIZED_NAME_PATTERN.formatted
 * (name)} — a wrapper around the name, not a string of its own). {@code probability} and
 * {@code gifted} are gone because they are <b>not the ability's</b>: they are the per-bee pair the
 * monolith's {@code BeeAbilityProperties} carried and {@code AbilityService.createAbility} copied
 * onto a fresh instance per bee. They are {@link AbilitySlot} here, which is the shape that keeps
 * one definition shared by every bee rather than one copy per bee.
 *
 * @see AbstractBoostAbility for the five abilities that also grant buffs
 * @see AbilityService for the registry and the selection filter
 */
@Data
public abstract class AbstractAbility {

    /**
     * The catalogue key. In the monolith this was both the {@code AbstractToken} name and the key
     * of the {@code Map<String, AbstractAbility>} on a {@code Bee}; here it is the key
     * {@link AbilityService} indexes by and the name a bee type's {@code abilities} entry refers
     * to. It has to agree with that entry, and nothing in this repository can check that yet —
     * {@code beeType.yml} is not ported. See {@link AbilityService}.
     */
    @NotBlank
    private String name;

    /**
     * {@code type: POLLEN | ATTACK | OTHER} in the YAML, resolved by name to this enum, so a
     * typo is a bind failure at {@code reload()} rather than an ability nothing ever picks.
     */
    @NotNull
    private AbilityType type;

    /**
     * Optional sound key for the client ({@code haste}, {@code focus}, {@code melody},
     * {@code impale}, …). Opaque here: the {@code mod} module has no sound code and no channel
     * carries it yet.
     */
    private String sound;

    /**
     * The monolith's {@code double duration}, verbatim and in whatever unit the file that
     * declared it meant. Most are seconds — {@code 4}, {@code 15}, {@code 45} — and two are not:
     * {@code water} declares {@code duration: 10000} and {@code easter-bunny} declares
     * {@code lifetime: 10000} with {@code lifetimePerLevel: 500}. Both are the monolith's own
     * numbers and both are kept as written; the only consumer was
     * {@code AbstractAbility.getDuration0()} = {@code Duration.ofMillis((long) (duration * 1000))},
     * which reached the screen as {@code effect.getDuration() * 1000} and belonged to
     * {@code StackableEffectContainer}, which is Wave 3's.
     */
    private double duration;

    /**
     * Which kind of ability this is, for an index and for an error message.
     *
     * <p>The Java class name rather than a config key, deliberately. The config key is already the
     * prefix this kind is registered at ({@link AbilityConfig#kind()}), so a second per-class
     * string constant would be a second thing that could drift from it, and the class name is the
     * thing a reader of a stack trace wants to see.
     */
    public String kind() {
        return getClass().getSimpleName();
    }

    /**
     * The buffs this ability grants, or {@link Map#of()} for the thirteen that grant none.
     *
     * <p>A default rather than an abstract method so the thirteen do not have to declare an empty
     * map, and so {@link AbilityService} can ask any ability the same question. The value is
     * {@code null} only if a subclass nulls it; see {@link AbstractBoostAbility#buffs}.
     */
    public Map<String, Stat> buffs() {
        return Map.of();
    }
}