package dev.matswuuu.beeswarm.payload.amulet.remove;

import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenAmuletRemoveMenuPayload {

    Map<String, Amulet> currentAmulets;

}
