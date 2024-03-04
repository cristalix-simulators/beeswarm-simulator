package org.matswuuu.structures;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;

@Manager
@Singleton
public final class StructureManagerImpl {
    private final UserManager userManager;
    private final WorldsManager worldsManager;

    @Inject
    public StructureManagerImpl(UserManager userManager, WorldsManager worldsManager) {
        this.userManager = userManager;
        this.worldsManager = worldsManager;
    }

    public void press(Player player, ModTransfer data) {
        val user = userManager.getUser(player);
        val world = data.readString();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        val structure = getStructure(world, x, y, z);

        val time = user.getCooldowns().get(structure.getKey());
        if (time != null) {
            if (time > System.currentTimeMillis() - structure.getCooldown() * 1_000) {
                Anime.killboardMessage(player, "§cПерезарядка...");
                return;
            }
        }

    //    structure.press(user);
    }

    private Structure getStructure(String worldName, double x, double y, double z) {
        val locationWorld = worldsManager.getLocationWorld(worldName);

        return locationWorld.getStructures().stream()
                .filter(s -> (s.getX1() == x) && (s.getY1() == y) && (s.getZ1() == z))
                .findFirst()
                .orElse(null);
    }
}
