package dev.matswuuu.beeswarm.celebration.easter.data;

import dev.matswuuu.beeswarm.celebration.data.CelebrationData;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.HashSet;
import java.util.Set;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CelebrationEasterData extends CelebrationData {

    Set<Long> found = new HashSet<>();

}
