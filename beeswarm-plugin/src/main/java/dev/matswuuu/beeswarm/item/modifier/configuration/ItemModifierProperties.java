package dev.matswuuu.beeswarm.item.modifier.configuration;

import dev.matswuuu.beeswarm.data.PassiveAbility;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierType;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

@Validated
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class ItemModifierProperties<T extends ItemModifier> {

    @NotNull
    String name;
    @NotNull
    String texture;
    @NotNull
    ModifierRarity rarity;
    @NotNull
    Set<ModifierType> type = EnumSet.noneOf(ModifierType.class);
    @NotNull
    Set<PassiveAbility> passives = EnumSet.noneOf(PassiveAbility.class);

    public abstract T createBaseModifier(String name);

    public abstract T createModifier(String name);

}
