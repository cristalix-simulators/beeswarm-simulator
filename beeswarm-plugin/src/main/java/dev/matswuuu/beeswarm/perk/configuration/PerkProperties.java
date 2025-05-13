package dev.matswuuu.beeswarm.perk.configuration;

import jakarta.validation.constraints.NotBlank;
import lombok.Value;

public record PerkProperties(@NotBlank String name) {

}
