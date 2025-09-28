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
    SPRINKLER(337);

    int id;
}