package dev.matswuuu.beeswarm.payload.item.change;

import lombok.Value;

import java.util.Collection;

@Value
public class ChangeModifiersPayload {

    Collection<String> modifierNames;

}
