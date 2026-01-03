package dev.matswuuu.beeswarm.payload.amulet.upgrade;

import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UpgradeAmuletPayload {

    EquipmentKey key;

}
