package dev.matswuuu.beeswarm.badge.data;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public enum BadgeType {
    JUNIOR(0, "beeswarm.badge.junior"),
    CADET(5, "beeswarm.badge.cadet"),
    HOTSHOT(10, "beeswarm.badge.hotshot"),
    ACE(15, "beeswarm.badge.ace"),
    MASTER(25, "beeswarm.badge.master"),
    GRANDMASTER(40, "beeswarm.badge.grandmaster");

    public static final BadgeType[] VALUES = BadgeType.values();

    int tickets;
    String rank;
}