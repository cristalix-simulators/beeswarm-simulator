package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.GamePlayerPacket;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class BoosterPacket extends GamePlayerPacket {

    String boosterName;
    boolean global;

}
