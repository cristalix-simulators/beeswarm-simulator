package dev.matswuuu.beeswarm.guide;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuideState {

    int currentNpc;
    int currentBranch;
    boolean clickedNpc;

}
