package dev.matswuuu.simulator.beeswarm.field.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.util.Map;

@Data
public class FieldDefinition {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @NotBlank
    private String zone;
    /**
     * key = flower name
     * value = this flower percentage on field
     */
    @NotEmpty
    private Map<@NotBlank String, @Range(min = 0, max = 1) Double> flowers;

}
