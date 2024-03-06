package org.matswuuu.structures;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class StructureManagerImpl {
    UserManager userManager;
    WorldsManager worldsManager;

    public boolean checkCooldown(Player player, ModTransfer data) {
        val user = userManager.getUser(player);
        val uuid = data.readUUID();

        val structure = worldsManager.getStructure(uuid);
        val time = user.getCooldowns().get(structure.getKey());

        if (time != null) {
            if (time > System.currentTimeMillis() - structure.getCooldown() * 1_000) {
                Anime.killboardMessage(player, "§cПерезарядка...");
                return true;
            }
        }

        return false;
    }
}
