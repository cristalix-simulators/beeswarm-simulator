package org.matswuuu.mob.enemymob.ant;

import org.matswuuu.mob.enemymob.EnemyMob;

public class Ant extends EnemyMob {

    public Ant(String name, String localizedName, String description, int maxHealth, int damage,
               double speed, float width, float height, double scale) {
        super(name, localizedName, description, maxHealth, damage,
                speed, width, height, 0, 0, 0, null, false, scale);
    }

}
