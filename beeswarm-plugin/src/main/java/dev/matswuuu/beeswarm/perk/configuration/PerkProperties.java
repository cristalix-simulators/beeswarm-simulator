package dev.matswuuu.beeswarm.perk.configuration;

import jakarta.validation.constraints.NotBlank;

public record PerkProperties(@NotBlank String name) {

}
