package dev.matswuuu.simulator.beeswarm.field.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.Set;

@Data
public class FieldConfig {

    @NotEmpty
    private Set<@Valid @NonNull FieldDefinition> fields;

}
