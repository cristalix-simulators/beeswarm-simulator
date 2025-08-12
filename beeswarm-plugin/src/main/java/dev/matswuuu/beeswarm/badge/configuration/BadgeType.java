package dev.matswuuu.beeswarm.badge.configuration;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum BadgeType {
    JUNIOR(0),
    CADET(5),
    HOTSHOT(10),
    ACE(15),
    MASTER(25),
    GRANDMASTER(40),
    IMMORTAL(55),
    ARCHON(100);

    public static final BadgeType[] VALUES = BadgeType.values();

    int tickets;
    String rank;

    BadgeType(int tickets) {
        this.tickets = tickets;
        this.rank = I18NPattern.BADGE_RANK_TEMPLATE_PATTERN.formatted(name().toLowerCase());
    }

}