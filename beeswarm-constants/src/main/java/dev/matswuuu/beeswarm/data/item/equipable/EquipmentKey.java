package dev.matswuuu.beeswarm.data.item.equipable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum EquipmentKey {
    HAT(302),
    BAG(303),
    BELT(304),
    BOOTS(305),
    TOOL(269),
    SPRINKLER(337),

    ANT_AMULET(337),
    SHELL_AMULET(337),
    MOON_AMULET(337),
    KING_BEETLE_AMULET(337),
    VICIOUS_AMULET(337),
    STAR_AMULET(337);

    int id;
}