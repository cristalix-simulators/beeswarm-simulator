package dev.matswuuu.beeswarm.phenomenon.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.Collections;
import java.util.Set;

@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class Phenomenon {

    Duration duration;
    Set<String> conflictingPhenomenons = Collections.emptySet();

}
