package dev.matswuuu.simulator.beeswarm.field.sprout.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * One sprout kind: the monolith's {@code sprout.type.<name>} object. Seven of them ship, and the
 * map key in {@code configs/sprout.yml} is the name.
 *
 * <h2>{@code name} is gone, and the key it duplicated is the identity</h2>
 *
 * <p>All seven monolith entries declared {@code name: "commonsprout"} — the same string as the key
 * they sit under — and nothing read it: the monolith resolved a sprout by key and then built its
 * display string from {@code I18NPattern.SPROUT_LOCALIZED_NAME_PATTERN}, which formats the key.
 * Dropping it makes a row unable to disagree with its own key, which is the same argument
 * {@code configs/structure.yml} records for its ten entries' dead {@code name:}.
 *
 * <h2>{@link #parent()} is the inheritance edge, and it is what makes the drop tables interesting</h2>
 *
 * <pre>{@code
 *     commonsprout                       (no parent)
 *       └── raresprout                  parent: commonsprout
 *             └── epicsprout             parent: raresprout
 *                   └── legendarysprout parent: epicsprout
 *                         └── emeraldsprout  parent: legendarysprout
 *     gummysprout                       (no parent)
 *     moonsprout                        (no parent)
 * }</pre>
 *
 * <p>A child's table is its parent's, enriched: the parent's rows are appended to each field the
 * child re-declares, fields the child does not mention are inherited whole, and the child's own
 * top-level {@link #itemDrop()} is folded into each of its fields. {@link SproutTables} is where
 * that happens and where the one quirk in the monolith's merge is documented.
 */
@Data
public class SproutDefinition {

    /**
     * The kind this one inherits from, or {@code null} for a root.
     *
     * <p>Not {@code @NotBlank}, because a null parent is the normal case for three of the seven and
     * because the monolith's own getter returned null for a key it did not find. {@link
     * SproutTables} resolves it against the whole map and names a parent that does not exist, or a
     * cycle, at resolution time — a boot failure rather than a silently empty table.
     */
    private String parent;

    /**
     * The low end of this kind's starting health, before the field's own scaling.
     *
     * <p>The monolith's {@code min} on the type object, and it is a raw pollen figure: 1 000 000 for
     * a common sprout up to 40 000 000 for an emerald one. {@link
     * dev.matswuuu.simulator.beeswarm.field.sprout.SproutService} rolls in {@code [min, max)} and
     * scales by {@code (beesRequired + 3) / 100}.
     *
     * <p>{@code @Positive} because a zero here would make every sprout pop on its first sweep: the
     * sweep pops when {@code total >= health}, and {@code total} starts at zero.
     */
    @Positive
    private long min = 1L;

    /** The high end of the starting health, exclusive. See {@link #min}. */
    @Positive
    private long max = 1L;

    /**
     * The rows every field of this kind gets in addition to its own.
     *
     * <p><b>For a kind with no descendants, these rows are dead.</b> Three of the seven kinds
     * declare them — common, gummy and moon — and {@code commonsprout}'s reach both its own fields
     * and all four descendants, while the gummy and moon ones reach <em>nothing</em>, because the
     * monolith only ever applied them at the moment a child merged. See {@link SproutTables} for the
     * mechanism, which is in-place mutation rather than a copy, and for why reproducing it is
     * deliberate: it is the shipped balance.
     */
    private List<SproutDrop> itemDrop = new ArrayList<>();

    /**
     * The per-field row sets, keyed by field name through {@link SproutFieldDrop#getName()}.
     *
     * <p>Fifteen of the sixteen fields ship here; {@code ant} is the exception and {@link
     * SproutFieldDrop#getName()} says why.
     */
    @Valid
    private List<SproutFieldDrop> fields = new ArrayList<>();

}
