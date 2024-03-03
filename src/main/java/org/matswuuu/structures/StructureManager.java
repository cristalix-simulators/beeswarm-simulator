package org.matswuuu.structures;

import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;

public interface StructureManager {
    Set<Structure> structures = new HashSet<>();

    Structure createStructure(int x1, int y1, int z1, String key, long cooldown);
    Structure createStructure(int x1, int y1, int z1);
    void press(Player player, ModTransfer data);
    void press(Player player, Structure structure);

    static void loadStructures(Player player) {
        val world = Worlds.getWorld(player.getWorld());

        val outData = new ModTransfer().writeString(world.name());
        world.getStructures().forEach(structure ->
                outData.writeDouble(structure.getX1())
                        .writeDouble(structure.getY1())
                        .writeDouble(structure.getZ1())
                        .writeDouble(structure.getX2())
                        .writeDouble(structure.getY2())
                        .writeDouble(structure.getZ2()));

        outData.send("bss:load_structures", player);
    }

    default void press(User user, String key) {
        user.getCooldowns().put(key, System.currentTimeMillis());
    }
}
