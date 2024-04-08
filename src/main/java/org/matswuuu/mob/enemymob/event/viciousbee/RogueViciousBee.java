package org.matswuuu.mob.enemymob.event.viciousbee;

import org.matswuuu.mob.enemymob.event.EventMob;

public class RogueViciousBee extends EventMob {

    public RogueViciousBee(int health) {
        super("vicious_bee", "шипастая пчела", "", health, 15, 8, 0.015, 2, 2,
                new String[]{"clover", "spider", "cactus", "rose", "mountain", "pepper"});
    }
}
