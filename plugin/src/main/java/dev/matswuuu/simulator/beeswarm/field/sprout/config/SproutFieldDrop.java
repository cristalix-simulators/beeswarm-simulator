package dev.matswuuu.simulator.beeswarm.field.sprout.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * One field's rows inside a sprout type: the monolith's
 * {@code sprout.type.<name>.fields[].itemDrop}, and the {@code fields[]} array's element type.
 *
 * <p>The monolith held these as a raw GSON {@code JsonObject} inside a hand-written merge, so this
 * is the first time the shape has had a class. Nothing is renamed and nothing is dropped — the
 * element has exactly the two keys the YAML declares, {@code name} and {@code itemDrop}.
 *
 * <h2>{@link #itemDrop()} is mutable, unlike its neighbours, and that is load-bearing</h2>
 *
 * <p>The merge in {@link SproutTables} appends to a field's list — a parent's rows into the child's
 * — which is what the monolith did to its {@code JsonArray} in place. Making this an immutable list
 * would force the whole merge to rebuild on every append; making it a {@link List} of the config's
 * own and appending to it would make a bound config grow every time it was resolved, which is the
 * defect {@link dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructure} was careful
 * not to introduce. So {@link SproutTables} <b>copies</b> before it merges: every list this class
 * hands out is fresh, and nothing here is ever mutated after {@code reload()} builds it.
 */
@Data
public class SproutFieldDrop {

    /**
     * The field this row set belongs to, matched against
     * {@link dev.matswuuu.simulator.beeswarm.field.Field#getName()} and against the sixteen
     * {@code name:} values in {@code configs/field.yml}.
     *
     * <p><b>The one field with no row set anywhere is {@code ant}.</b> All seven sprout tables
     * declare fifteen of the sixteen fields, and {@code ant} — the one {@link
     * dev.matswuuu.simulator.beeswarm.field.FieldColor#INFINITIVE} field — is the missing one,
     * which is consistent: neither sprout producer can reach it ({@code getRandomField} skips
     * {@code INFINITIVE} unconditionally and the random spawn filters it out too). See
     * {@link SproutTables#tableFor} for what a sprout on a field with no rows pays.
     */
    @NotBlank
    private String name = "";

    /** This field's own rows. Never null; empty when the YAML states none. */
    private List<SproutDrop> itemDrop = new ArrayList<>();

}
