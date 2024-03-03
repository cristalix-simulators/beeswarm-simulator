package org.matswuuu.structures.converter;

import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.events.PlayerListener;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.Worlds;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

public class InstantConverter extends Structure {

    public InstantConverter(int x, int y, int z, int id) {
        super(x, y, z, "INSTANT_CONVERTER_" + id, 15 * 60);
    }
}
