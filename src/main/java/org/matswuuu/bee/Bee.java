package org.matswuuu.bee;

import lombok.Getter;
import lombok.Setter;
import org.matswuuu.user.User;

import java.util.HashMap;
import java.util.UUID;

@Getter
@Setter
public class Bee {
    private static final HashMap<Integer, Long> LEVEL_BOND = new HashMap<Integer, Long>() {{
        put(2, 10L);
        put(3, 50L);
        put(4, 250L);
        put(5, 1_000L);
        put(6, 5_000L);
        put(7, 20_000L);
        put(8, 80_000L);
        put(9, 350_000L);
        put(10, 800_000L);
    }};

    private final UUID uuid;
    private final User user;
    private BeeType type;
    private int damage;
    private int level = 1;
    private Long bond = 0L;
    private boolean gifted = false;
    private int gatherAmount = 0;
    private int productionAmount = 0;

    public Bee(UUID uuid, User user, BeeType type) {
        this.uuid = uuid;
        this.user = user;
        this.type = type;
        this.damage = type.getDamage();

        user.getBees().add(this);
    }
}
