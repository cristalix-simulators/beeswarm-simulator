package dev.matswuuu.simulator.beeswarm.field;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The registered {@code simulator.beeswarm.field} config: the field list, keyed by name.
 *
 * <p>The monolith had {@code FieldProperties}, bound by Spring to the prefix
 * {@code beeswarm.field}, and a second {@code FieldConfiguration} bound to {@code field} — two
 * beans for one list. This is the one that survives.
 *
 * <p>{@link #getFields()} is {@code @NotEmpty} rather than optional, so a {@code field.yml} that
 * parses but declares nothing is a startup failure instead of a server with no fields and no
 * diagnostic. That is the same choice every other platform config bean makes, and it means
 * {@code field.yml} has to ship real content — see the file.
 */
@Data
public class FieldConfig {

    @NotEmpty
    private List<@Valid @NotNull FieldDefinition> fields = Collections.emptyList();

    /**
     * The definitions by field name, in declaration order.
     *
     * <p>Not a Lombok getter and not a second property: a getter that reshaped {@link #fields}
     * would make {@code field.yml}'s array bind into something the bean never stored, which is
     * exactly the ambiguity {@code OreConfig} avoids by keeping its definitions a set and
     * looking them up explicitly.
     *
     * @throws IllegalStateException if two fields share a name — which would silently drop one
     */
    public Map<String, FieldDefinition> getFieldsByName() {
        Map<String, FieldDefinition> byName = new LinkedHashMap<>();
        for (FieldDefinition definition : fields) {
            FieldDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two fields in simulator.beeswarm.field are named '" + definition.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

}
