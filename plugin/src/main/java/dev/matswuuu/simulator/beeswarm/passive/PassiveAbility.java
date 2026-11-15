package dev.matswuuu.simulator.beeswarm.passive;

import lombok.Data;

import java.time.Duration;

@Data
public abstract class PassiveAbility {

    private String name;
    private String displayName;
    private Duration cooldown;

}
