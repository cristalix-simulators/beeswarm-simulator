package org.matswuuu.mob.enemymob.ant;

import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.utils.annotations.JsonCache;

public class Ant extends EnemyMob {

    public Ant(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
               double speed, float width, float height) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius,
                speed, width, height, 0, 0, 0, null, false);
    }

}
