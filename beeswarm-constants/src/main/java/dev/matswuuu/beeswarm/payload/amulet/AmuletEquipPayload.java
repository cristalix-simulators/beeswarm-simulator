package dev.matswuuu.beeswarm.payload.amulet;

import dev.matswuuu.beeswarm.data.amulet.Amulet;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletEquipPayload {

    Collection<Amulet> amulets;

}
