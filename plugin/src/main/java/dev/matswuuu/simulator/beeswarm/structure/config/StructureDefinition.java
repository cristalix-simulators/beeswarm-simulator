package dev.matswuuu.simulator.beeswarm.structure.config;

import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureType;
import dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructure;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * One structure as {@code configs/structure.yml} declares it — the monolith's seven structure files
 * ({@code antAccessor.yml}, {@code blender.yml}, {@code booster.yml}, {@code dispenser.yml},
 * {@code instantConverter.yml}, {@code sprout-summoner.yml} and the bounding-box-only
 * {@code structure.yml}), merged into one list on one prefix.
 *
 * <h2>Four keys are gone, and three of them were dead in the monolith</h2>
 *
 * <ul>
 *   <li><b>{@code class:} — gone.</b> The monolith's {@code StructureConfiguration} did
 *       {@code Class.forName(jsonObject.get("class").getAsString())} and cast the result, which is
 *       how one YAML string chose between six subclasses. {@link #type} is an enum member instead,
 *       so a typo is a binding failure naming the six valid values rather than a
 *       {@code ClassNotFoundException} at boot. See {@link StructureType} for why the subclasses
 *       existed at all.</li>
 *   <li><b>{@code name:} — gone, and it was dead already.</b> All nine of the monolith's entries
 *       declared it and <em>none</em> of the six constructors took it; the family name was
 *       hardcoded in each {@code super(...)} call. It is now {@link StructureType#getName()}.</li>
 *   <li><b>{@code items:} (dispenser) and the blender's recipe list — gone.</b> The dispenser's map
 *       had exactly one reader, {@code RewardService.reward(...)}; the blender's fifteen recipes had
 *       exactly one, {@code BlenderService.craft}. Neither subsystem is ported, so carrying the data
 *       would be a field nothing reads. {@link #type} is the discriminator, so the entries keep
 *       their id, point and cooldown and the payload is re-added by the slice that needs it.</li>
 *   <li><b>{@code answer:} — gone.</b> The monolith's answers were Russian localization
 *       <em>keys</em>, displayed only inside a Wada {@code Dialog}. {@link StructureType}'s class
 *       comment has all four keys.</li>
 * </ul>
 *
 * <h2>{@code location:} is renamed {@code point:}, because it is a name and not a location</h2>
 *
 * <p>Every one of the ten entries wrote {@code location: "booster-red"} — the same string as the
 * id, or a point name like {@code "ant-pass-disp"} and {@code "converter-1"}. It became a Bukkit
 * {@code Location} inside a Jackson deserializer, so by the time any code could read it the fact
 * that it was a <em>map point</em> had been lost. Calling it {@code point} is what keeps
 * {@link #toStructure()} free of Bukkit.
 *
 * <p>Note that the ids and points are not the same strings: {@code ant-pass-dispenser} stands on
 * {@code ant-pass-disp}, and the three instant converters are {@code instant-converter-1..3} on
 * {@code converter-1..3}. Both are carried verbatim from the monolith, because the point names live
 * in the map files and the ids live in the resource-pack texture names
 * ({@code resources/textures/npc/structure/<id>-npc.png}) and neither is this repository's to
 * rename.
 */
@Data
public class StructureDefinition {

    @NotNull
    private StructureType type;

    @NotBlank
    private String id;

    @NotBlank
    private String point;

    /**
     * The cooldown in seconds, or {@code null} to take {@link StructureType#defaultCooldownSeconds()}.
     *
     * <p>{@code structure.yml} states one on every entry anyway, so this is a default rather than a
     * requirement — except for {@link StructureType#DISPENSER}, whose only cooldown the monolith ever
     * had came from its {@code cooldown: "pt2h"} and which therefore has no default at all. See
     * {@link #toStructure()}.
     */
    @DecimalMin("0.0")
    private Long cooldownSeconds;

    /**
     * The field colour a booster boosts. Required for {@link StructureType#BOOSTER}, refused for
     * every other kind, and checked both ways in {@link #toStructure()}.
     *
     * <p>The monolith had no such check: it read {@code color:} into {@code Booster}'s constructor
     * and no other kind had a colour field to receive one, so a stray key on a dispenser was a
     * Jackson unknown-property answer that the monolith's mapper swallowed and this project's would
     * reject. Checking it here turns both mistakes into a startup failure naming the entry.
     */
    private FieldColor color;

    /**
     * The runtime structure this entry describes.
     *
     * @throws IllegalStateException naming the entry when its type needs a colour and states none,
     *         states one it has no use for, or leaves a kind with no default cooldown unstated
     */
    public Structure toStructure() {
        long millis = resolveCooldownMillis();
        if (this.type == StructureType.BOOSTER) {
            if (this.color == null) {
                throw new IllegalStateException("Structure '" + this.id + "' is a booster and declares "
                        + "no colour, so there is no field for it to boost");
            }
            return new BoosterStructure(this.type, this.id, this.point, millis, this.color);
        }
        if (this.color != null) {
            throw new IllegalStateException("Structure '" + this.id + "' is a " + this.type.getName()
                    + " and declares colour '" + this.color + "', which only a booster has");
        }
        return new Structure(this.type, this.id, this.point, millis);
    }

    /**
     * The entry's cooldown in milliseconds, from the config or the type's default.
     *
     * <p><b>The unit conversion happens here and nowhere else.</b> The config and
     * {@link StructureType} both speak seconds - the monolith's {@code pt2h} and its
     * {@code TimeUnit.MINUTES.toMillis(1)} were the same idea in two notations - and
     * {@link Structure#getCooldownMillis()} is milliseconds, because that is what
     * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer#getStructureCooldowns()} stores
     * next to a {@code System.currentTimeMillis()}. Rounding is {@link Math#round} so a fractional
     * second is not truncated to the one below it.
     */
    private long resolveCooldownMillis() {
        Long declared = this.cooldownSeconds;
        if (declared != null) {
            return Math.round(declared * 1000.0);
        }
        Long fallback = this.type.defaultCooldownSeconds();
        if (fallback == null) {
            throw new IllegalStateException("Structure '" + this.id + "' is a " + this.type.getName()
                    + " and declares no cooldownSeconds, and this kind has no default: the monolith "
                    + "read the dispenser's cooldown from its own config entry");
        }
        return Math.round(fallback * 1000.0);
    }
}