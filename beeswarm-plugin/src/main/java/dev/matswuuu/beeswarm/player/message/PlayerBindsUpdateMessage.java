package dev.matswuuu.beeswarm.player.message;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerBindsUpdateMessage extends Message {

    Map<String, Integer> binds;

}
