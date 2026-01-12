package dev.matswuuu.beeswarm.payload.amulet.remove;

import lombok.Value;

import java.util.Collection;

@Value
public class ChangeAmuletsPayload {

    Collection<String> amuletNames;

}
