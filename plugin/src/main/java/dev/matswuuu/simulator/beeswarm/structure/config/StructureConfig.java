package dev.matswuuu.simulator.beeswarm.structure.config;

import dev.matswuuu.simulator.beeswarm.structure.Structure;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The registered {@code simulator.beeswarm.structure} config: every structure in declaration order,
 * keyed by id.
 *
 * <p>The monolith had <b>seven</b> files for these ten structures, each declaring the bare key
 * {@code structure}, and a {@code StructureConfiguration} that walked one array and built
 * {@code Map<String, Structure>} keyed by id. One list on one prefix is the platform's shape, and
 * {@code configs/README.md} records why: every {@code *.yml} is merged into one tree and each
 * {@code ConfigSupplier} binds by dotted path, so a file a value lives in is a convention rather
 * than a binding rule.
 *
 * <p>Declaration order is preserved rather than {@code Set}, for the same reason
 * {@link dev.matswuuu.simulator.beeswarm.item.config.BssItemConfig} keeps it: the monolith's order
 * was the order the NPCs appeared in and nothing else, but a {@code Set} would throw it away for no
 * gain. Duplicate <em>ids</em> are rejected because the registry is keyed by id — two structures
 * sharing one would mean one NPC and one cooldown that silently belonged to the other.
 */
@Data
public class StructureConfig {

    @NotEmpty
    private List<@Valid @NotNull StructureDefinition> structures = Collections.emptyList();

    /**
     * The structures by id, in declaration order — {@link dev.matswuuu.simulator.beeswarm.field.FieldConfig#getFieldsByName()}
     * is the same method for the same reason.
     *
     * @throws IllegalStateException if two structures share an id
     */
    public Map<String, Structure> getStructuresById() {
        Map<String, Structure> byId = new LinkedHashMap<>();
        for (StructureDefinition definition : this.structures) {
            Structure structure = definition.toStructure();
            Structure previous = byId.put(structure.getId(), structure);
            if (previous != null) {
                throw new IllegalStateException("Two structures in simulator.beeswarm.structure are "
                        + "named '" + structure.getId() + "'");
            }
        }
        return Collections.unmodifiableMap(byId);
    }

}
