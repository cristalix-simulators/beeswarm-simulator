package org.matswuuu.mob.enemymob.event;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventMobManager {
    Map<UUID, List<UUID>> attackers = new HashMap<>();

    @Inject
    public EventMobManager() {
        ModTransfer.registerChannel("bss:eventmob_loc", (p, data) ->
                data.send("bss:update_mob_loc")); // uuid, x, y, z
    }

    private void responseCurrentLocation(UUID mobUuid) {
        val pUuid = attackers.get(mobUuid).getFirst();

        new ModTransfer()
                .writeUUID(mobUuid)
                .send("bss:get_eventmob_loc", Bukkit.getPlayer(pUuid));
    }
}
