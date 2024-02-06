package org.matswuuu.hive;

import lombok.Getter;
import net.minecraft.server.v1_12_R1.EntityItemFrame;
import org.bukkit.entity.Player;
import org.matswuuu.user.User;

import java.util.HashMap;
import java.util.List;

public class Hive {
    @Getter
    public final static HashMap<User, List<EntityItemFrame>> frames = new HashMap<>();

    public static void convert(Player player) {

    }
}
