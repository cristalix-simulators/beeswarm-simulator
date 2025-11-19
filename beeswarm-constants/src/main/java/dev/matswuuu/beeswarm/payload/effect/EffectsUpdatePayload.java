package dev.matswuuu.beeswarm.payload.effect;

import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import lombok.Value;

import java.util.Set;
import java.util.UUID;

@Value
public class EffectsUpdatePayload {

    Set<UUID> removeEffects;
    Set<EffectContainer> addEffects;

}
