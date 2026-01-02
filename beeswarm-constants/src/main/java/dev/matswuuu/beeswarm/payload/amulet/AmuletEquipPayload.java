package dev.matswuuu.beeswarm.payload.amulet;

import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Collection;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletEquipPayload {

    Collection<Amulet> amulets;

}
