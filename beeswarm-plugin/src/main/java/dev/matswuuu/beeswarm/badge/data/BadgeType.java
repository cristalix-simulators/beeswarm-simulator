package dev.matswuuu.beeswarm.badge.data;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public enum BadgeType {
    CADET(5),
    HOTSHOT(10),
    ACE(15),
    MASTER(25),
    GRANDMASTER(40);

    public static final BadgeType[] VALUES = BadgeType.values();

    int tickets;
}