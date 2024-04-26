package org.matswuuu.token;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.matswuuu.event.token.UserCollectsTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenManager {

    Map<UUID, AbstractToken> active = new HashMap<>();

    @Inject
    public TokenManager(FieldManager fieldManager) {
        UserModTransfer.registerUserChannel("bss:collect_token", (u, data) -> {
            val tokenUuid = data.readUUID();
            val ownerUuid = data.readUUID();
            val x = data.readDouble();
            val y = data.readDouble();
            val z = data.readDouble();

            val player = u.getPlayer();
            val loc = new Location(player.getWorld(), x, y, z);
            val fb = fieldManager.getFlowerBlock(loc.getBlock());

            new ModTransfer()
                    .writeUUID(tokenUuid)
                    .send("bss:remove_token");

            new UserCollectsTokenEvent(u, ownerUuid, active.get(tokenUuid), fb).callEvent();
        });

        UserModTransfer.registerPlayerChannel("bss:token_despawn", (_, data) -> {
            val tokenUuid = data.readUUID();

            active.remove(tokenUuid);
        });
    }

    public void put(UUID uuid, AbstractToken token) {
        active.put(uuid, token);
    }

}
