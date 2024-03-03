package org.matswuuu.structures;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;

@Manager
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class StructureManagerImpl implements StructureManager {
    private final UserManager userManager;

    public void press(Player player, ModTransfer data) {
        val user = userManager.getUser(player);
        val world = data.readString();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        val structure = structures.stream()
                .filter(s -> s.getWorld().equals(world) && (s.getX1() == x) && (s.getY1() == y) && (s.getZ1() == z))
                .findFirst()
                .orElse(null);

        val time = user.getCooldowns().get(structure.getKey());
        if (time != null) {
            if (time > System.currentTimeMillis() - structure.getCooldown() * 1_000) {
                Anime.killboardMessage(player, "§cПерезарядка...");
                return;
            }
        }

        structure.press(user);
    }
}
